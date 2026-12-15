package com.library.dao;

import com.library.entity.Reader;
import com.library.util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 读者信息 DAO（成员3）
 */
public class ReaderDao {

    /** 按编号或姓名模糊查询全部读者 */
    public List<Reader> list(String keyword) {
        List<Reader> list = new ArrayList<>();
        String sql = "SELECT * FROM reader WHERE reader_no LIKE ? OR name LIKE ? ORDER BY reader_no";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            String kw = "%" + (keyword == null ? "" : keyword.trim()) + "%";
            ps.setString(1, kw);
            ps.setString(2, kw);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(map(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /** 按读者编号精确查询 */
    public Reader getByReaderNo(String readerNo) {
        if (readerNo == null || readerNo.trim().isEmpty()) return null;
        String sql = "SELECT * FROM reader WHERE reader_no = ?";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, readerNo.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public Reader getById(int readerId) {
        String sql = "SELECT * FROM reader WHERE reader_id = ?";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, readerId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /** 新增读者，读者编号不能重复 */
    public boolean add(Reader r) throws Exception {
        String sql = "INSERT INTO reader (reader_no, name, gender, phone, max_borrow, status) VALUES (?,?,?,?,?,?)";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, r.getReaderNo());
            ps.setString(2, r.getName());
            ps.setString(3, r.getGender());
            ps.setString(4, r.getPhone());
            ps.setInt(5, r.getMaxBorrow());
            ps.setString(6, r.getStatus());
            ps.executeUpdate();
            return true;
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new Exception("读者编号已存在：" + r.getReaderNo());
        }
    }

    /** 修改读者基本信息 */
    public boolean update(Reader r) throws Exception {
        String sql = "UPDATE reader SET reader_no=?, name=?, gender=?, phone=?, status=? WHERE reader_id=?";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, r.getReaderNo());
            ps.setString(2, r.getName());
            ps.setString(3, r.getGender());
            ps.setString(4, r.getPhone());
            ps.setString(5, r.getStatus());
            ps.setInt(6, r.getReaderId());
            return ps.executeUpdate() > 0;
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new Exception("读者编号已存在：" + r.getReaderNo());
        }
    }

    /** 单独设置借阅数量上限 */
    public boolean updateMaxBorrow(int readerId, int maxBorrow) throws Exception {
        if (maxBorrow <= 0) throw new Exception("借阅上限必须大于 0");
        String sql = "UPDATE reader SET max_borrow = ? WHERE reader_id = ?";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, maxBorrow);
            ps.setInt(2, readerId);
            return ps.executeUpdate() > 0;
        }
    }

    /** 删除读者；该读者还有未归还的借阅记录时不允许删除 */
    public boolean delete(int readerId) throws Exception {
        String check = "SELECT COUNT(*) FROM borrow_record WHERE reader_id = ? AND status <> 'returned'";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(check)) {
            ps.setInt(1, readerId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getInt(1) > 0) {
                    throw new Exception("该读者还有未归还的图书，不能删除");
                }
            }
        }
        String sql = "DELETE FROM reader WHERE reader_id = ?";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, readerId);
            return ps.executeUpdate() > 0;
        }
    }

    /** 统计读者当前在借数量（未归还的记录条数） */
    public int countOutstanding(int readerId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM borrow_record WHERE reader_id = ? AND status <> 'returned'";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, readerId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private Reader map(ResultSet rs) throws SQLException {
        Reader r = new Reader();
        r.setReaderId(rs.getInt("reader_id"));
        r.setReaderNo(rs.getString("reader_no"));
        r.setName(rs.getString("name"));
        r.setGender(rs.getString("gender"));
        r.setPhone(rs.getString("phone"));
        r.setMaxBorrow(rs.getInt("max_borrow"));
        r.setStatus(rs.getString("status"));
        return r;
    }
}
