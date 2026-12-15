package com.library.dao;

import com.library.entity.Book;
import com.library.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

/**
 * 图书 DAO：图书增删改查 + 多条件联合检索
 * 查询时联 category 表，把分类名一起带出来，表格直接就能显示
 */
public class BookDao {

    // 公共查询字段：书表 + 分类名（左连接，分类为空也能查出来）
    private static final String BASE_SELECT =
            "SELECT b.book_id, b.isbn, b.title, b.author, b.publisher, "
          + "b.category_id, b.stock, b.total, c.name AS category_name "
          + "FROM book b LEFT JOIN category c ON b.category_id = c.category_id ";

    // 1. 查询全部图书
    public List<Book> findAll() {
        List<Book> list = new ArrayList<>();
        String sql = BASE_SELECT + "ORDER BY b.book_id";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    // 2. 按 id 查一本
    public Book findById(int bookId) {
        String sql = BASE_SELECT + "WHERE b.book_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, bookId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    // 3. 按 ISBN 查（新增时判断 ISBN 是否重复）
    public Book findByIsbn(String isbn) {
        String sql = BASE_SELECT + "WHERE b.isbn = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, isbn);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    // 4. 新增图书
    public boolean insert(Book b) {
        String sql = "INSERT INTO book (isbn, title, author, publisher, category_id, stock, total) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, b.getIsbn());
            ps.setString(2, b.getTitle());
            ps.setString(3, b.getAuthor());
            ps.setString(4, b.getPublisher());
            ps.setInt(5, b.getCategoryId());
            ps.setInt(6, b.getStock());
            ps.setInt(7, b.getTotal());
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // 5. 修改图书
    public boolean update(Book b) {
        String sql = "UPDATE book SET isbn = ?, title = ?, author = ?, publisher = ?, "
                   + "category_id = ?, stock = ?, total = ? WHERE book_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, b.getIsbn());
            ps.setString(2, b.getTitle());
            ps.setString(3, b.getAuthor());
            ps.setString(4, b.getPublisher());
            ps.setInt(5, b.getCategoryId());
            ps.setInt(6, b.getStock());
            ps.setInt(7, b.getTotal());
            ps.setInt(8, b.getBookId());
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // 6. 删除图书
    public boolean delete(int bookId) {
        String sql = "DELETE FROM book WHERE book_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, bookId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * 7. 多条件联合检索（动态拼 SQL）
     * 书名 / 作者 / ISBN 用模糊匹配，分类用精确匹配；
     * 传 null 或空字符串的条件会自动跳过，所以四个都能单独用，也能任意组合。
     *
     * @param title      书名关键字，可为 null
     * @param author     作者关键字，可为 null
     * @param categoryId 分类 id，传 0 或负数表示不限
     * @param isbn       ISBN 关键字，可为 null
     */
    public List<Book> search(String title, String author, int categoryId, String isbn) {
        List<Book> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(BASE_SELECT).append("WHERE 1 = 1 ");
        List<Object> params = new ArrayList<>();

        if (title != null && !title.trim().isEmpty()) {
            sql.append("AND b.title LIKE ? ");
            params.add("%" + title.trim() + "%");
        }
        if (author != null && !author.trim().isEmpty()) {
            sql.append("AND b.author LIKE ? ");
            params.add("%" + author.trim() + "%");
        }
        if (categoryId > 0) {
            sql.append("AND b.category_id = ? ");
            params.add(categoryId);
        }
        if (isbn != null && !isbn.trim().isEmpty()) {
            sql.append("AND b.isbn LIKE ? ");
            params.add("%" + isbn.trim() + "%");
        }
        sql.append("ORDER BY b.book_id");

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    /**
     * 8. 借书 / 还书时改库存
     * delta 传 -1 表示借出一本，传 +1 表示归还一本；
     * 库存不会减到负数，也不会超过馆藏总数。
     */
    public boolean changeStock(int bookId, int delta) {
        String sql = "UPDATE book SET stock = stock + ? WHERE book_id = ? AND stock + ? >= 0 AND stock + ? <= total";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, delta);
            ps.setInt(2, bookId);
            ps.setInt(3, delta);
            ps.setInt(4, delta);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // 结果集 → 实体
    private Book mapRow(ResultSet rs) throws Exception {
        Book b = new Book();
        b.setBookId(rs.getInt("book_id"));
        b.setIsbn(rs.getString("isbn"));
        b.setTitle(rs.getString("title"));
        b.setAuthor(rs.getString("author"));
        b.setPublisher(rs.getString("publisher"));
        b.setCategoryId(rs.getInt("category_id"));
        b.setStock(rs.getInt("stock"));
        b.setTotal(rs.getInt("total"));
        b.setCategoryName(rs.getString("category_name"));
        return b;
    }
}
