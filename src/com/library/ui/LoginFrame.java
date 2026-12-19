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

        JLabel titleLabel = new JLabel("欢迎使用图书管理系统");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 20));
        titleLabel.setBounds(90, 30, 250, 30);
        add(titleLabel);

        JLabel userLabel = new JLabel("账号:");
        userLabel.setBounds(80, 90, 50, 25);
        add(userLabel);

        userText = new JTextField(20);
        userText.setBounds(130, 90, 160, 25);
        add(userText);

        JLabel passLabel = new JLabel("密码:");
        passLabel.setBounds(80, 130, 50, 25);
        add(passLabel);

        passText = new JPasswordField(20);
        passText.setBounds(130, 130, 160, 25);
        add(passText);

        JButton loginButton = new JButton("登录");
        loginButton.setBounds(130, 180, 80, 30);
        add(loginButton);

        JButton exitButton = new JButton("退出");
        exitButton.setBounds(210, 180, 80, 30);
        add(exitButton);

        exitButton.addActionListener(e -> System.exit(0));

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
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}