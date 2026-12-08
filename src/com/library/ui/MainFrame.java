package com.library.ui;

import javax.swing.*;

public class MainFrame extends JFrame {
    public MainFrame() {
        setTitle("图书管理系统 - 主界面");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        // 添加菜单栏
        JMenuBar menuBar = new JMenuBar();
        JMenu systemMenu = new JMenu("系统");
        JMenuItem logoutItem = new JMenuItem("注销登录");
        systemMenu.add(logoutItem);
        menuBar.add(systemMenu);
        setJMenuBar(menuBar);

        JLabel welcomeLabel = new JLabel("欢迎进入系统！", JLabel.CENTER);
        welcomeLabel.setFont(new java.awt.Font("微软雅黑", java.awt.Font.BOLD, 24));
        add(welcomeLabel);
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new MainFrame().setVisible(true);
        });
    }
}