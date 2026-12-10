package com.library.ui;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {
    
    // 接收登录传过来的角色
    private String role;

    // 构造方法：接收角色参数
    public MainFrame(String role) {
        this.role = role;
        
        setTitle("图书管理系统 - 主界面 (" + (role.equals("admin") ? "管理员" : "读者") + ")");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        // 创建菜单栏
        JMenuBar menuBar = new JMenuBar();

        // ================= 1. 系统菜单（所有人都有） =================
        JMenu systemMenu = new JMenu("系统");
        JMenuItem logoutItem = new JMenuItem("注销登录");
        JMenuItem exitItem = new JMenuItem("退出系统");
        systemMenu.add(logoutItem);
        systemMenu.add(exitItem);
        menuBar.add(systemMenu);

        // ================= 2. 权限区分菜单 =================
        if ("admin".equals(role)) {
            // ---------------- 管理员专属菜单 ----------------
            
            // 图书管理
            JMenu bookMenu = new JMenu("图书管理");
            bookMenu.add(new JMenuItem("添加图书"));
            bookMenu.add(new JMenuItem("图书列表"));
            bookMenu.add(new JMenuItem("分类管理"));
            menuBar.add(bookMenu);

            // 读者管理
            JMenu readerMenu = new JMenu("读者管理");
            readerMenu.add(new JMenuItem("添加读者"));
            readerMenu.add(new JMenuItem("读者列表"));
            menuBar.add(readerMenu);
            
            // 借阅管理
            JMenu borrowMenu = new JMenu("借阅管理");
            borrowMenu.add(new JMenuItem("借书登记"));
            borrowMenu.add(new JMenuItem("还书登记"));
            menuBar.add(borrowMenu);
            
            // 统计报表
            JMenu reportMenu = new JMenu("统计报表");
            reportMenu.add(new JMenuItem("借阅排行榜"));
            menuBar.add(reportMenu);

        } else {
            // ---------------- 普通读者专属菜单 ----------------
            
            // 图书查询
            JMenu searchMenu = new JMenu("图书查询");
            searchMenu.add(new JMenuItem("查询图书"));
            menuBar.add(searchMenu);

            // 我的借阅
            JMenu myBorrowMenu = new JMenu("我的借阅");
            myBorrowMenu.add(new JMenuItem("当前借阅"));
            myBorrowMenu.add(new JMenuItem("历史记录"));
            myBorrowMenu.add(new JMenuItem("我的预约"));
            menuBar.add(myBorrowMenu);
        }

        // 把菜单栏加到窗口上
        setJMenuBar(menuBar);

        // 中间的欢迎文本
        JLabel welcomeLabel = new JLabel("欢迎您，" + role + "！请点击上方菜单开始操作。", JLabel.CENTER);
        welcomeLabel.setFont(new Font("微软雅黑", Font.BOLD, 24));
        add(welcomeLabel);

        // ================= 3. 按钮事件 =================
        // 注销登录
        logoutItem.addActionListener(e -> {
            this.dispose(); // 关闭主界面
            new LoginFrame().setVisible(true); // 重新打开登录界面
        });

        // 退出系统
        exitItem.addActionListener(e -> System.exit(0));
    }
}