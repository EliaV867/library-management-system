package com.library.service;

import com.library.dao.BorrowDAO;
import com.library.dao.FineRecordDAO;
import com.library.dao.ReservationDAO;
import com.library.entity.Borrow;
import com.library.entity.FineRecord;
import com.library.entity.Reservation;
import com.library.util.DBUtil;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

public class BorrowService {
    private BorrowDAO borrowDAO = new BorrowDAO();
    private FineRecordDAO fineDAO = new FineRecordDAO();
    private ReservationDAO reservationDAO = new ReservationDAO();

    private static final double FINE_PER_DAY = 1.0;

    public String returnBook(Integer borrowId){
        double amount = 0;
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            conn.setAutoCommit(false);

            Borrow borrow = borrowDAO.getBorrowById(borrowId);
            if(borrow == null){
                return "不存在这条借阅记录";
            }
            if(borrow.getReturnDate() != null){
                return "这本书已经归还过了";
            }

            LocalDate today = LocalDate.now();
            LocalDate due = borrow.getDueDate();
            long overdueDays = 0;
            if(today.isAfter(due)){
                overdueDays = ChronoUnit.DAYS.between(due, today);
            }

            borrowDAO.updateReturnDate(borrowId, today);

            if(overdueDays > 0){
                amount = overdueDays * FINE_PER_DAY;
                FineRecord fine = new FineRecord();
                fine.setBorrowId(borrowId);
                fine.setReaderId(borrow.getReaderId());
                fine.setOverdueDays((int)overdueDays);
                fine.setFineAmount(amount);
                fine.setFineDate(today);
                fine.setIsPaid(0);
                fineDAO.addFine(fine);
            }

            conn.commit();
            if(overdueDays > 0){
                return "归还成功！逾期" + overdueDays + "天，罚款：" + amount + " 元";
            }else{
                return "归还成功，无罚款";
            }
        } catch (SQLException e) {
            try {
                if(conn != null) conn.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            e.printStackTrace();
            return "归还失败，数据库异常";
        } finally {
            DBUtil.close(conn, null);
        }
    }

    public List<FineRecord> getMyFines(int readerId){
        return fineDAO.getFineByReaderId(readerId);
    }

    public String payFine(Integer fineId){
        boolean res = fineDAO.payFine(fineId);
        if(res){
            return "缴费成功";
        }else{
            return "缴费失败，找不到这条罚款记录";
        }
    }

    public String reserveBook(Integer readerId, Integer bookId) {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            conn.setAutoCommit(false);

            int stock = borrowDAO.getBookStock(conn, bookId);
            if (stock > 0) {
                conn.rollback();
                return "该书还有库存，不需要预约，可以直接借阅";
            }

            boolean exists = reservationDAO.checkReservation(conn, readerId, bookId);
            if (exists) {
                conn.rollback();
                return "您已经预约过这本书，不能重复预约";
            }

            Reservation reservation = new Reservation();
            reservation.setReaderId(readerId);
            reservation.setBookId(bookId);
            reservation.setReserveDate(LocalDate.now());
            reservation.setStatus("等待中");

            reservationDAO.addReservation(reservation);

            conn.commit();
            return "预约成功，请等待图书到馆";
        } catch (Exception e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            e.printStackTrace();
            return "预约失败：" + e.getMessage();
        } finally {
            DBUtil.close(conn, null);
        }
    }
}
