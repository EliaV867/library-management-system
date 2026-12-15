package com.library.dao;

import com.library.entity.BorrowRecord;
import com.library.util.DBUtil;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * 借阅记录 DAO（成员3）
 * 借书 / 还书都使用 JDBC 事务，保证「写借阅记录」与「加减图书库存」要么同时成功，要么同时回滚。
 */
public class BorrowRecordDao {

    /** 借期天数 */
    public static final int BORROW_DAYS = 30;
    /** 每次续借顺延天数 */
    public static final int RENEW_DAYS = 15;
    /** 最大续借次数 */
    public static final int MAX_RENEW = 1;

    /**
     * 借书登记：输入读者编号 + 图书 ISBN。
     * 事务内依次校验读者存在 / 未被冻结 / 未超借阅上限 / 图书有库存，然后写记录并扣库存。
     *
     * @return 新生成的借阅记录
     * @throws Exception 校验不通过时抛出可直接提示用户的消息
     */
    public BorrowRecord borrowBook(String readerNo, String isbn) throws Exception {
        if (readerNo == null || readerNo.trim().isEmpty()) throw new Exception("请填写读者编号");
        if (isbn == null || isbn.trim().isEmpty()) throw new Exception("请填写图书 ISBN");

        Connection c = null;
        try {
            c = DBUtil.getConnection();
            c.setAutoCommit(false);

            // 1. 锁定读者行
            int readerId;
            String readerStatus;
            int maxBorrow;
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT reader_id, status, max_borrow FROM reader WHERE reader_no = ? FOR UPDATE")) {
                ps.setString(1, readerNo.trim());
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) throw new Exception("读者编号不存在：" + readerNo);
                    readerId = rs.getInt("reader_id");
                    readerStatus = rs.getString("status");
                    maxBorrow = rs.getInt("max_borrow");
                }
            }
            if ("frozen".equals(readerStatus)) throw new Exception("该读者已被冻结，不能借书");

            // 2. 校验在借数量
            int outstanding = 0;
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT COUNT(*) FROM borrow_record WHERE reader_id = ? AND status <> 'returned'")) {
                ps.setInt(1, readerId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) outstanding = rs.getInt(1);
                }
            }
            if (outstanding >= maxBorrow) {
                throw new Exception("该读者在借数量已达上限（" + maxBorrow + " 本），请先归还图书");
            }

            // 3. 锁定图书行并校验库存
            int bookId;
            int stock;
            String title;
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT book_id, stock, title FROM book WHERE isbn = ? FOR UPDATE")) {
                ps.setString(1, isbn.trim());
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) throw new Exception("ISBN 不存在：" + isbn);
                    bookId = rs.getInt("book_id");
                    stock = rs.getInt("stock");
                    title = rs.getString("title");
                }
            }
            if (stock <= 0) throw new Exception("《" + title + "》库存不足，暂不能借阅");

            // 4. 同书不可重复借用（同一读者未还的同一本书）
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT COUNT(*) FROM borrow_record WHERE reader_id = ? AND book_id = ? AND status <> 'returned'")) {
                ps.setInt(1, readerId);
                ps.setInt(2, bookId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        throw new Exception("该读者已借有《" + title + "》尚未归还");
                    }
                }
            }

            // 5. 写借阅记录
            LocalDate today = LocalDate.now();
            LocalDate due = today.plusDays(BORROW_DAYS);
            int borrowId;
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO borrow_record (reader_id, book_id, borrow_date, due_date, renew_count, status) "
                            + "VALUES (?,?,?,?,0,'borrowed')", Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, readerId);
                ps.setInt(2, bookId);
                ps.setDate(3, Date.valueOf(today));
                ps.setDate(4, Date.valueOf(due));
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    keys.next();
                    borrowId = keys.getInt(1);
                }
            }

            // 6. 扣库存
            try (PreparedStatement ps = c.prepareStatement(
                    "UPDATE book SET stock = stock - 1 WHERE book_id = ? AND stock > 0")) {
                ps.setInt(1, bookId);
                if (ps.executeUpdate() == 0) throw new Exception("库存更新失败，请重试");
            }

            c.commit();

            BorrowRecord r = new BorrowRecord();
            r.setBorrowId(borrowId);
            r.setReaderId(readerId);
            r.setBookId(bookId);
            r.setReaderNo(readerNo.trim());
            r.setIsbn(isbn.trim());
            r.setTitle(title);
            r.setBorrowDate(today);
            r.setDueDate(due);
            r.setRenewCount(0);
            r.setStatus("borrowed");
            return r;

        } catch (Exception e) {
            if (c != null) {
                try { c.rollback(); } catch (SQLException ignored) { }
            }
            throw e;
        } finally {
            if (c != null) {
                try { c.setAutoCommit(true); c.close(); } catch (SQLException ignored) { }
            }
        }
    }

    /**
     * 续借：只允许「在借 / 逾期」记录，且续借次数未达上限。
     * 成功后 due_date 顺延 15 天，renew_count + 1。
     */
    public BorrowRecord renew(int borrowId) throws Exception {
        try (Connection c = DBUtil.getConnection()) {
            c.setAutoCommit(false);
            try {
                String readerNo, isbn, title, status;
                int renewCount;
                LocalDate dueDate;
                try (PreparedStatement ps = c.prepareStatement(
                        "SELECT r.reader_no, b.isbn, b.title, br.status, br.renew_count, br.due_date "
                                + "FROM borrow_record br "
                                + "JOIN reader r ON r.reader_id = br.reader_id "
                                + "JOIN book b ON b.book_id = br.book_id "
                                + "WHERE br.borrow_id = ? FOR UPDATE")) {
                    ps.setInt(1, borrowId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) throw new Exception("借阅记录不存在");
                        readerNo = rs.getString("reader_no");
                        isbn = rs.getString("isbn");
                        title = rs.getString("title");
                        status = rs.getString("status");
                        renewCount = rs.getInt("renew_count");
                        dueDate = rs.getDate("due_date").toLocalDate();
                    }
                }
                if ("returned".equals(status)) throw new Exception("该图书已归还，不能续借");
                if (renewCount >= MAX_RENEW) {
                    throw new Exception("已续借 " + renewCount + " 次，达到上限（最多 " + MAX_RENEW + " 次）");
                }

                LocalDate newDue = dueDate.plusDays(RENEW_DAYS);
                try (PreparedStatement ps = c.prepareStatement(
                        "UPDATE borrow_record SET due_date = ?, renew_count = renew_count + 1, "
                                + "status = CASE WHEN status = 'overdue' THEN 'overdue' ELSE 'borrowed' END "
                                + "WHERE borrow_id = ?")) {
                    ps.setDate(1, Date.valueOf(newDue));
                    ps.setInt(2, borrowId);
                    ps.executeUpdate();
                }
                c.commit();

                BorrowRecord r = new BorrowRecord();
                r.setBorrowId(borrowId);
                r.setReaderNo(readerNo);
                r.setIsbn(isbn);
                r.setTitle(title);
                r.setDueDate(newDue);
                r.setRenewCount(renewCount + 1);
                r.setStatus(status);
                return r;
            } catch (Exception e) {
                try { c.rollback(); } catch (SQLException ignored) { }
                throw e;
            }
        }
    }

    /**
     * 还书：事务内回写归还日期与状态，并回补库存。
     */
    public boolean returnBook(int borrowId) throws Exception {
        try (Connection c = DBUtil.getConnection()) {
            c.setAutoCommit(false);
            try {
                int bookId;
                String status;
                try (PreparedStatement ps = c.prepareStatement(
                        "SELECT book_id, status FROM borrow_record WHERE borrow_id = ? FOR UPDATE")) {
                    ps.setInt(1, borrowId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) throw new Exception("借阅记录不存在");
                        bookId = rs.getInt("book_id");
                        status = rs.getString("status");
                    }
                }
                if ("returned".equals(status)) throw new Exception("该记录已经归还，无需重复操作");

                try (PreparedStatement ps = c.prepareStatement(
                        "UPDATE borrow_record SET return_date = CURDATE(), status = 'returned' WHERE borrow_id = ?")) {
                    ps.setInt(1, borrowId);
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = c.prepareStatement(
                        "UPDATE book SET stock = stock + 1 WHERE book_id = ?")) {
                    ps.setInt(1, bookId);
                    ps.executeUpdate();
                }
                c.commit();
                return true;
            } catch (Exception e) {
                try { c.rollback(); } catch (SQLException ignored) { }
                throw e;
            }
        }
    }

    /**
     * 借阅记录查询：按读者（编号/姓名）、图书（ISBN/书名）、借阅日期区间、状态组合查询。
     * 条件为空表示不限制。
     */
    public List<BorrowRecord> search(String readerKeyword, String bookKeyword,
                                     LocalDate startDate, LocalDate endDate, String status) {
        StringBuilder sql = new StringBuilder(
                "SELECT br.*, r.reader_no, r.name AS reader_name, b.isbn, b.title "
                        + "FROM borrow_record br "
                        + "JOIN reader r ON r.reader_id = br.reader_id "
                        + "JOIN book b ON b.book_id = br.book_id WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (readerKeyword != null && !readerKeyword.trim().isEmpty()) {
            sql.append(" AND (r.reader_no LIKE ? OR r.name LIKE ?)");
            String kw = "%" + readerKeyword.trim() + "%";
            params.add(kw);
            params.add(kw);
        }
        if (bookKeyword != null && !bookKeyword.trim().isEmpty()) {
            sql.append(" AND (b.isbn LIKE ? OR b.title LIKE ?)");
            String kw = "%" + bookKeyword.trim() + "%";
            params.add(kw);
            params.add(kw);
        }
        if (startDate != null) {
            sql.append(" AND br.borrow_date >= ?");
            params.add(Date.valueOf(startDate));
        }
        if (endDate != null) {
            sql.append(" AND br.borrow_date <= ?");
            params.add(Date.valueOf(endDate));
        }
        if (status != null && !"-1".equals(status) && !status.isEmpty()) {
            sql.append(" AND br.status = ?");
            params.add(status);
        }
        sql.append(" ORDER BY br.borrow_date DESC, br.borrow_id DESC");

        List<BorrowRecord> list = new ArrayList<>();
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /** 读者端：只看自己的借阅记录 */
    public List<BorrowRecord> listByReaderNo(String readerNo) {
        return search(readerNo, null, null, null, null);
    }

    /**
     * 把到期未还的记录标记为「逾期」，打开借还/查询页面时调用即可，无需定时任务。
     */
    public int refreshOverdue() {
        String sql = "UPDATE borrow_record SET status = 'overdue' "
                + "WHERE status = 'borrowed' AND return_date IS NULL AND due_date < CURDATE()";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            return ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
            return 0;
        }
    }

    private BorrowRecord map(ResultSet rs) throws SQLException {
        BorrowRecord r = new BorrowRecord();
        r.setBorrowId(rs.getInt("borrow_id"));
        r.setReaderId(rs.getInt("reader_id"));
        r.setBookId(rs.getInt("book_id"));
        Date bd = rs.getDate("borrow_date");
        if (bd != null) r.setBorrowDate(bd.toLocalDate());
        Date dd = rs.getDate("due_date");
        if (dd != null) r.setDueDate(dd.toLocalDate());
        Date rd = rs.getDate("return_date");
        if (rd != null) r.setReturnDate(rd.toLocalDate());
        r.setRenewCount(rs.getInt("renew_count"));
        r.setStatus(rs.getString("status"));
        r.setReaderNo(rs.getString("reader_no"));
        r.setReaderName(rs.getString("reader_name"));
        r.setIsbn(rs.getString("isbn"));
        r.setTitle(rs.getString("title"));
        return r;
    }
}
