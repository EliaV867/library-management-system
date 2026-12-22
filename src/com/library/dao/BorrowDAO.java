
	package com.library.dao;

import com.library.entity.Borrow;
import com.library.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

public class BorrowDAO {

    // 根据借阅id查询一条借阅记录
    public Borrow getBorrowById(Integer borrowId) throws SQLException {
        String sql = "select * from borrow_record where borrow_id = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, borrowId);
            rs = pstmt.executeQuery();
            if (rs.next()) {
                Borrow b = new Borrow();
                b.setBorrowId(rs.getInt("borrow_id"));
                b.setReaderId(rs.getInt("reader_id"));
                b.setBookId(rs.getInt("book_id"));
                if(rs.getDate("borrow_date") != null)
                    b.setBorrowDate(rs.getDate("borrow_date").toLocalDate());
                if(rs.getDate("due_date") != null)
                    b.setDueDate(rs.getDate("due_date").toLocalDate());
                if(rs.getDate("return_date") != null)
                    b.setReturnDate(rs.getDate("return_date").toLocalDate());
                return b;
            }
            return null;
        } finally {
            DBUtil.close(null, pstmt, rs);
        }
    }

    // 更新归还日期
    public void updateReturnDate(Integer borrowId, LocalDate returnDate) throws SQLException {
        String sql = "update borrow_record set return_date = ? where borrow_id = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setDate(1, java.sql.Date.valueOf(returnDate));
            pstmt.setInt(2, borrowId);
            pstmt.executeUpdate();
        } finally {
            DBUtil.close(null, pstmt, null);
        }
    }

    // 查询图书库存（给预约功能用）
    public int getBookStock(Connection conn, Integer bookId) throws SQLException {
        String sql = "select stock from book where book_id = ?";
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, bookId);
            rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("stock");
            }
            return 0;
        } finally {
            DBUtil.close(null, pstmt, rs);
        }
    }
}
