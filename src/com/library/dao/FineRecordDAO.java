package com.library.dao;
import com.library.entity.FineRecord;
import com.library.util.DBUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;



public class FineRecordDAO {

	    //新增罚款记录
	    public boolean addFine(FineRecord fine){
	    	String sql = "insert into fine_record(borrow_id,reader_id,overdue_days,fine_amount,fine_date,is_paid) values (?,?,?,?,?,?)";
	    	Connection conn = null;
	    	PreparedStatement pstmt = null;
	    	try {
	    	    conn = DBUtil.getConnection();
	    	    pstmt = conn.prepareStatement(sql);
	    	    pstmt.setInt(1, fine.getBorrowId());
	    	    pstmt.setInt(2, fine.getReaderId());
	    	    pstmt.setInt(3, fine.getOverdueDays());
	    	    pstmt.setDouble(4, fine.getFineAmount());
	    	    pstmt.setObject(5, fine.getFineDate());
	    	    pstmt.setInt(6, fine.getIsPaid());
	    	    int count = pstmt.executeUpdate();
	    	    return count > 0;
	    	} catch (SQLException e) {
	    	    e.printStackTrace();
	    	} finally {
	    	    DBUtil.close(conn, pstmt);
	    	}
	    	return false;

	    }
	        // 根据读者id查询所有罚款
	        public List<FineRecord> getFineByReaderId1(String readerId){
	            List<FineRecord> list = new ArrayList<>();
	            String sql = "select * from fine_record where reader_id = ?";
	            Connection conn = null;
	            PreparedStatement pstmt = null;
	            ResultSet rs = null;
	            try{
	                conn = DBUtil.getConnection();
	                pstmt = conn.prepareStatement(sql);
	                pstmt.setString(1, readerId);
	                rs = pstmt.executeQuery();
	                while(rs.next()){
	                    FineRecord fr = new FineRecord();
	                    fr.setFineId(rs.getInt("fine_id"));
	                    fr.setBorrowId(rs.getInt("borrow_id"));
	                    fr.setReaderId(rs.getInt("reader_id"));
	                    fr.setOverdueDays(rs.getInt("overdue_days"));
	                    fr.setFineAmount(rs.getDouble("fine_amount"));
	                    fr.setFineDate(rs.getObject("fine_date", LocalDate.class));
	                    fr.setIsPaid(rs.getInt("is_paid"));
	                    list.add(fr);
	                }

	            }catch (SQLException e){
	                e.printStackTrace();
	            }finally {
	                DBUtil.close(conn,pstmt,rs);
	            }
	            return list;
	        }

	        // 缴纳罚款，修改isPaid为1
	        public boolean payFine(Integer fineId){
	            String sql = "update fine_record set is_paid = 1 where fine_id = ?";
	            Connection conn = null;
	            PreparedStatement pstmt = null;
	            try{
	                conn = DBUtil.getConnection();
	                pstmt = conn.prepareStatement(sql);
	                pstmt.setInt(1, fineId);
	                int count = pstmt.executeUpdate();
	                return count > 0;
	            }catch (SQLException e){
	                e.printStackTrace();
	            }finally {
	                DBUtil.close(conn,pstmt,null);
	            }
	            return false;
	        }
	        
	     // 罚款方法：根据读者id，查询该读者所有罚款记录
	        public List<FineRecord> getFineByReaderId(int readerId){
	            String sql = "select * from fine_record where reader_id = ?";
	            Connection conn = null;
	            PreparedStatement pstmt = null;
	            ResultSet rs = null;
	            List<FineRecord> list = new ArrayList<>();
	            try {
	                conn = DBUtil.getConnection();
	                pstmt = conn.prepareStatement(sql);
	                pstmt.setLong(1, readerId);
	                rs = pstmt.executeQuery();
	                while(rs.next()){
	                    FineRecord f = new FineRecord();
	                    f.setFineId(rs.getInt("fine_id"));
	                    f.setBorrowId(rs.getInt("borrow_id"));
	                    f.setReaderId(rs.getInt("reader_id"));
	                    f.setOverdueDays(rs.getInt("overdue_days"));
	                    f.setFineAmount(rs.getDouble("fine_amount"));
	                    f.setFineDate(rs.getObject("fine_date", LocalDate.class));
	                    f.setIsPaid(rs.getInt("is_paid"));
	                    list.add(f);
	                }
	            } catch (SQLException e) {
	                e.printStackTrace();
	            } finally {
	                DBUtil.close(conn, pstmt, rs);
	            }
	            return list;
	        }

	     // 缴费方法：把这条罚款记录改成已缴费 is_paid = 1
	        public boolean payFine1(Integer fineId){
	            String sql = "update fine_record set is_paid = 1 where fine_id = ?";
	            Connection conn = null;
	            PreparedStatement pstmt = null;
	            try {
	                conn = DBUtil.getConnection();
	                pstmt = conn.prepareStatement(sql);
	                pstmt.setInt(1, fineId);
	                int count = pstmt.executeUpdate();
	                return count > 0;
	            } catch (SQLException e) {
	                e.printStackTrace();
	            } finally {
	                DBUtil.close(conn, pstmt);
	            }
	            return false;
	        }

	    }
