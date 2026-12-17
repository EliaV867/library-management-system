package com.library.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import com.library.dao.UserDao;
import com.library.entity.User;

public class LoginFrame extends JFrame {
    private JTextField userText;
    private JPasswordField passText;

    public LoginFrame() {
        setTitle("图书管理系统 - 登录");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(null);
        getContentPane().setBackground(UIComponentFactory.BG_COLOR); // 背景色美化

        // 标题
        JLabel titleLabel = new JLabel("欢迎使用图书管理系统");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 20));
        titleLabel.setBounds(90, 30, 250, 30);
        add(titleLabel);

        // 用户名
        JLabel userLabel = new JLabel("账号:");
        userLabel.setFont(UIComponentFactory.GLOBAL_FONT);
        userLabel.setBounds(80, 90, 50, 25);
        add(userLabel);

        userText = new JTextField(20);
        userText.setBounds(130, 90, 160, 25);
        add(userText);

        // 密码
        JLabel passLabel = new JLabel("密码:");
        passLabel.setFont(UIComponentFactory.GLOBAL_FONT);
        passLabel.setBounds(80, 130, 50, 25);
        add(passLabel);

        passText = new JPasswordField(20);
        passText.setBounds(130, 130, 160, 25);
        add(passText);

        // 登录按钮（使用美化按钮）
        JButton loginButton = UIComponentFactory.createPrimaryButton("登录");
        loginButton.setBounds(130, 180, 80, 30);
        add(loginButton);

        // 退出按钮（使用美化按钮）
        JButton exitButton = UIComponentFactory.createButton("退出");
        exitButton.setBounds(210, 180, 80, 30);
        add(exitButton);

        // 退出事件
        exitButton.addActionListener(e -> System.exit(0));

        // 登录事件
        loginButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String username = userText.getText().trim();
                String password = new String(passText.getPassword()).trim();

                if (username.isEmpty() || password.isEmpty()) {
                    JOptionPane.showMessageDialog(LoginFrame.this, "账号和密码不能为空！");
                    return;
                }

                UserDao userDao = new UserDao();
                User loggedInUser = userDao.login(username, password);

                if (loggedInUser != null) {
                    JOptionPane.showMessageDialog(LoginFrame.this, "登录成功！角色：" + loggedInUser.getRole());
                    LoginFrame.this.dispose();
                    new MainFrame(loggedInUser.getRole(), loggedInUser.getUsername()).setVisible(true);
                } else {
                    JOptionPane.showMessageDialog(LoginFrame.this, "账号或密码错误！", "错误", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
    }

    public static void main(String[] args) {
        // 设置全局字体
        Font globalFont = new Font("微软雅黑", Font.PLAIN, 14);
        UIManager.put("Button.font", globalFont);
        UIManager.put("Label.font", globalFont);
        UIManager.put("TextField.font", globalFont);
        UIManager.put("PasswordField.font", globalFont);
        UIManager.put("OptionPane.messageFont", globalFont);
        UIManager.put("OptionPane.buttonFont", globalFont);

        // 切换成 Windows 系统外观（更现代）
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}