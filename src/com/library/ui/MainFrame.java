package com.library.ui;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {
    private String role;
    private String username;
    private JPanel centerPanel;
    private CardLayout cardLayout;

    public MainFrame(String role, String username) {
        this.role = role;
        this.username = username;

        setTitle("图书管理系统 (" + (role.equals("admin") ? "管理员" : "读者") + ") - " + username);
        setSize(850, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // ================= 1. 初始化卡片面板 =================
        cardLayout = new CardLayout();
        centerPanel = new JPanel(cardLayout);
        
        // 基础卡片
        centerPanel.add(createWelcomePanel(), "welcome"); 

        // ⭐️ 成员2写的卡片：图书信息管理 + 分类管理
        BookManagePanel bookManagePanel = new BookManagePanel();
        CategoryManagePanel categoryManagePanel = new CategoryManagePanel(bookManagePanel::loadCategories);
        centerPanel.add(bookManagePanel, "book_manage");
        centerPanel.add(categoryManagePanel, "category_manage");

        centerPanel.add(createPlaceholderPanel("【借阅管理界面 - 占位】"), "borrow_manage");
        centerPanel.add(createPlaceholderPanel("【图书查询界面 - 占位】"), "search");
        
        // ⭐️ 成员5写的卡片
        centerPanel.add(new OverduePanel(), "overdue");
        centerPanel.add(new Top10Panel(), "top10");
        
        add(centerPanel, BorderLayout.CENTER);

        // ================= 2. 构建菜单栏 =================
        JMenuBar menuBar = new JMenuBar();
        
        // 系统菜单（公共）
        JMenu systemMenu = new JMenu("系统");
        JMenuItem changePwdItem = new JMenuItem("修改密码");
        JMenuItem logoutItem = new JMenuItem("注销登录");
        systemMenu.add(changePwdItem);
        systemMenu.add(logoutItem);
        menuBar.add(systemMenu);

        // ================= 3. 权限控制 =================
        if ("admin".equals(role)) {
            // --- 管理员菜单 ---
            JMenu bookMenu = new JMenu("图书管理");
            JMenuItem bookItem = new JMenuItem("图书列表");
            bookItem.addActionListener(e -> cardLayout.show(centerPanel, "book_manage"));
            bookMenu.add(bookItem);

            JMenuItem categoryItem = new JMenuItem("分类管理");
            categoryItem.addActionListener(e -> cardLayout.show(centerPanel, "category_manage"));
            bookMenu.add(categoryItem);

            menuBar.add(bookMenu);

            // ⭐️ 管理员专属的统计报表菜单
            JMenu reportMenu = new JMenu("统计报表");
            
            JMenuItem overdueItem = new JMenuItem("逾期未还名单");
            overdueItem.addActionListener(e -> cardLayout.show(centerPanel, "overdue"));
            reportMenu.add(overdueItem);
            
            JMenuItem top10Item = new JMenuItem("借阅排行榜");
            top10Item.addActionListener(e -> cardLayout.show(centerPanel, "top10"));
            reportMenu.add(top10Item);
            
            menuBar.add(reportMenu);
            
        } else {
            // --- 读者菜单 ---
            JMenu searchMenu = new JMenu("图书查询");
            JMenuItem searchItem = new JMenuItem("去查询");
            searchItem.addActionListener(e -> cardLayout.show(centerPanel, "search"));
            searchMenu.add(searchItem);
            menuBar.add(searchMenu);
        }

        setJMenuBar(menuBar);

        // ================= 4. 按钮事件绑定 =================
        changePwdItem.addActionListener(e -> new PasswordFrame(this.username).setVisible(true));
        logoutItem.addActionListener(e -> {
            this.dispose();
            new LoginFrame().setVisible(true);
        });
    }

    // 辅助方法：欢迎面板
    private JPanel createWelcomePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        JLabel label = new JLabel("欢迎使用图书管理系统，请点击上方菜单开始操作。", JLabel.CENTER);
        label.setFont(new Font("微软雅黑", Font.BOLD, 24));
        panel.add(label, BorderLayout.CENTER);
        return panel;
    }

    // 辅助方法：占位面板
    private JPanel createPlaceholderPanel(String text) {
        JPanel panel = new JPanel();
        panel.setBackground(new Color(240, 248, 255));
        panel.add(new JLabel(text));
        return panel;
    }
}