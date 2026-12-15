package com.library.dao;

import com.library.entity.Reservation;
import com.library.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ReservationDAO {

    //新增预约
    public int addReservation(Reservation res) throws SQLException {
        String sql = "INSERT INTO reservation(reader_id,book_id,reserve_date,status) VALUES (?,?,?,?)";
        Connection conn = DBUtil.getConnection();
        PreparedStatement pstmt = conn.prepareStatement(sql,PreparedStatement.RETURN_GENERATED_KEYS);
        // 如果 reader_id 是字符串：用 setString
        pstmt.setInt(1, res.getReaderId());
        pstmt.setInt(2, res.getBookId());
        pstmt.setDate(3, java.sql.Date.valueOf(res.getReserveDate()));
        pstmt.setString(4, res.getStatus());
        int affect = pstmt.executeUpdate();
        DBUtil.close(conn,pstmt);
        return affect;
    }

    // 判断该读者是否已经预约这本书
    public boolean checkReservation(Connection conn, Integer readerId, Integer bookId) throws SQLException {
        String sql = "select count(*) from reservation where reader_id = ? and book_id = ?";
        PreparedStatement pstmt = conn.prepareStatement(sql);
        pstmt.setInt(1, readerId);
        pstmt.setInt(2, bookId);
        ResultSet rs = pstmt.executeQuery();
        if(rs.next()){
            return rs.getInt(1) > 0;
        }
        return false;
    }
}
