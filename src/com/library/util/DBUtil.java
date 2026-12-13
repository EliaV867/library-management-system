package com.library.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBUtil {
    // 注意这一行，最后面已经帮你加上了 allowPublicKeyRetrieval=true
    private static final String URL = "jdbc:mysql://localhost:3306/library_db?useSSL=false&serverTimezone=Asia/Shanghai&characterEncoding=utf8&allowPublicKeyRetrieval=true";
    private static final String USER = "root";        // 你的 MySQL 用户名
    private static final String PASSWORD = "066129Liu2";  // ⚠️ 这里必须是你自己电脑上 MySQL 的密码！

    public static Connection getConnection() {
        Connection conn = null;
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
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

    public static void main(String[] args) {
        getConnection();
    }
}