package com.library.ui;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {
    private String role;
    private String username;
    
    // 卡片布局的核心面板
    private JPanel centerPanel;
    private CardLayout cardLayout;

    public MainFrame(String role, String username) {
        this.role = role;
        this.username = username;
        
        setTitle("图书管理系统 (" + (role.equals("admin") ? "管理员" : "读者") + ") - " + username);
        setSize(850, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // 1. 初始化卡片布局的中间面板
        cardLayout = new CardLayout();
        centerPanel = new JPanel(cardLayout);
        
        // --- 添加各种“卡片”（这里先用纯色 JPanel 占位，等组员写好界面后，替换成他们的类）---
        JPanel welcomePanel = createColorPanel("欢迎使用系统！请点击上方菜单", Color.WHITE);
        centerPanel.add(welcomePanel, "welcome");
        
        // 管理员和读者的功能占位卡片
        centerPanel.add(createColorPanel("【此处将显示图书管理界面】", Color.LIGHT_GRAY), "book_manage");
        centerPanel.add(createColorPanel("【此处将显示读者管理界面】", Color.LIGHT_GRAY), "reader_manage");
        centerPanel.add(createColorPanel("【此处将显示借阅管理界面】", Color.LIGHT_GRAY), "borrow_manage");
        centerPanel.add(createColorPanel("【此处将显示统计报表界面】", Color.LIGHT_GRAY), "report");
        
        centerPanel.add(createColorPanel("【此处将显示图书查询界面】", Color.CYAN), "search");
        centerPanel.add(createColorPanel("【此处将显示我的借阅界面】", Color.CYAN), "my_borrow");

        add(centerPanel, BorderLayout.CENTER);

        // 2. 构建菜单栏
        JMenuBar menuBar = new JMenuBar();
        
        // 系统菜单
        JMenu systemMenu = new JMenu("系统");
        JMenuItem changePwdItem = new JMenuItem("修改密码");
        JMenuItem logoutItem = new JMenuItem("注销登录");
        systemMenu.add(changePwdItem);
        systemMenu.add(logoutItem);
        menuBar.add(systemMenu);

        // 根据角色添加不同菜单，并绑定卡片切换事件
        if ("admin".equals(role)) {
            JMenu bookMenu = new JMenu("图书管理");
            JMenuItem bookItem = new JMenuItem("图书列表");
            bookItem.addActionListener(e -> cardLayout.show(centerPanel, "book_manage"));
            bookMenu.add(bookItem);
            menuBar.add(bookMenu);
            
            // 依葫芦画瓢...
        } else {
            JMenu searchMenu = new JMenu("图书查询");
            JMenuItem searchItem = new JMenuItem("去查询");
            searchItem.addActionListener(e -> cardLayout.show(centerPanel, "search"));
            searchMenu.add(searchItem);
            menuBar.add(searchMenu);
        }

        setJMenuBar(menuBar);

        // 3. 绑定系统按钮事件
        changePwdItem.addActionListener(e -> new PasswordFrame(this.username).setVisible(true));
        logoutItem.addActionListener(e -> {
            this.dispose();
            new LoginFrame().setVisible(true); // 假设你的 LoginFrame 还有个无参构造
        });
    }

    // 辅助方法：快速创建一个带文字和背景色的面板用于占位
    private JPanel createColorPanel(String text, Color bgColor) {
        JPanel panel = new JPanel();
        panel.setBackground(bgColor);
        panel.add(new JLabel(text));
        return panel;
    }
}