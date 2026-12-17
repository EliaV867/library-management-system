package com.library.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
//这是一个工具类，专门负责和MySQL数据库建立连接。方法通常是静态的，直接类名.方法名调用即可
public class DBUtil {
    // 注意这一行，最后面已经帮你加上了 allowPublicKeyRetrieval=true
    private static final String URL = "jdbc:mysql://localhost:3306/library_db?useSSL=false&serverTimezone=Asia/Shanghai&characterEncoding=utf8&allowPublicKeyRetrieval=true";//数据库的地址
    private static final String USER = "root";        // 你的 MySQL 用户名
    private static final String PASSWORD = "123456";  // 自己电脑上 MySQL 的密码！
//获取数据库连接
    public static Connection getConnection() {
        Connection conn = null;
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");//加载MySQL的驱动。
            conn = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println("数据库连接成功！");
        } catch (ClassNotFoundException e) {
            System.out.println("找不到MySQL驱动，请检查jar包是否导入！");
            e.printStackTrace();
        } catch (SQLException e) {
            System.out.println("数据库连接失败，请检查账号密码或服务是否开启！");
            e.printStackTrace();
        }
        return conn;
    }

    /**
     * 统一释放资源（两个参数版本，给不需要 ResultSet 的 DAO / Service 用）
     */
    public static void close(Connection conn, Statement stmt) {
        close(conn, stmt, null);
    }

    /**
     * 统一释放资源（三个参数版本）。
     * 任何参数传 null 都会被跳过，所以 close(null, pstmt, rs) 这种只关 stmt/rs 的写法也能用。
     */
    public static void close(Connection conn, Statement stmt, ResultSet rs) {
        if (rs != null) {
            try {
                rs.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        if (stmt != null) {
            try {
                stmt.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    public static void main(String[] args) {
        getConnection();
    }
}