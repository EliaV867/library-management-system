package com.library.ui;

import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {
    public LoginFrame() {
        setTitle("图书管理系统 - 登录");
        setSize(400, 300); // 窗口大小
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // 居中显示
        setLayout(null); // 使用绝对布局（方便初学者自己摆位置）

        // 标题标签
        JLabel titleLabel = new JLabel("欢迎使用图书管理系统");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 20));
        titleLabel.setBounds(90, 30, 250, 30);
        add(titleLabel);

        // 用户名
        JLabel userLabel = new JLabel("账号:");
        userLabel.setBounds(80, 90, 50, 25);
        add(userLabel);
        JTextField userText = new JTextField(20);
        userText.setBounds(130, 90, 160, 25);
        add(userText);

        // 密码
        JLabel passLabel = new JLabel("密码:");
        passLabel.setBounds(80, 130, 50, 25);
        add(passLabel);
        JPasswordField passText = new JPasswordField(20);
        passText.setBounds(130, 130, 160, 25);
        add(passText);

        // 登录按钮
        JButton loginButton = new JButton("登录");
        loginButton.setBounds(130, 180, 80, 30);
        add(loginButton);

        // 注册/退出按钮
        JButton exitButton = new JButton("退出");
        exitButton.setBounds(210, 180, 80, 30);
        add(exitButton);
    }

    // 测试窗口能否弹出
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new LoginFrame().setVisible(true);
        });
    }
}