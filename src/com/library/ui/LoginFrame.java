package com.library.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import com.library.util.DBUtil;

public class LoginFrame extends JFrame {
    // 把输入框声明为成员变量，方便后面的点击事件获取里面的内容
    private JTextField userText;
    private JPasswordField passText;

    public LoginFrame() {
        setTitle("图书管理系统 - 登录");
        setSize(400, 300); // 窗口大小
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // 居中显示
        setLayout(null); // 使用绝对布局

        // 标题标签
        JLabel titleLabel = new JLabel("欢迎使用图书管理系统");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 20));
        titleLabel.setBounds(90, 30, 250, 30);
        add(titleLabel);

        // 用户名
        JLabel userLabel = new JLabel("账号:");
        userLabel.setBounds(80, 90, 50, 25);
        add(userLabel);
        userText = new JTextField(20);
        userText.setBounds(130, 90, 160, 25);
        add(userText);

        // 密码
        JLabel passLabel = new JLabel("密码:");
        passLabel.setBounds(80, 130, 50, 25);
        add(passLabel);
        passText = new JPasswordField(20);
        passText.setBounds(130, 130, 160, 25);
        add(passText);

        // 登录按钮
        JButton loginButton = new JButton("登录");
        loginButton.setBounds(130, 180, 80, 30);
        add(loginButton);

        // 退出按钮
        JButton exitButton = new JButton("退出");
        exitButton.setBounds(210, 180, 80, 30);
        add(exitButton);

        // ================= 新增的点击事件逻辑 =================

        // 点击退出按钮，关闭程序
        exitButton.addActionListener(e -> System.exit(0));

        // 点击登录按钮，去数据库验证
        loginButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String username = userText.getText().trim();
                String password = new String(passText.getPassword()).trim();

                // 1. 校验空值
                if (username.isEmpty() || password.isEmpty()) {
                    JOptionPane.showMessageDialog(LoginFrame.this, "账号和密码不能为空！");
                    return;
                }

                // 2. 连接数据库验证
                try (Connection conn = DBUtil.getConnection()) {
                    String sql = "SELECT role FROM user WHERE username = ? AND password = ?";
                    PreparedStatement ps = conn.prepareStatement(sql);
                    ps.setString(1, username);
                    ps.setString(2, password);
                    ResultSet rs = ps.executeQuery();

                    if (rs.next()) {
                        // 查到数据，说明登录成功
                        String role = rs.getString("role");
                        JOptionPane.showMessageDialog(LoginFrame.this, "登录成功！您的角色是：" + role);
                        
                        // 关闭当前登录窗口
                        LoginFrame.this.dispose(); 
                        
                        // 打开主界面
                        new MainFrame(role).setVisible(true);
                        
                    } else {
                        // 没查到，说明账号密码错
                        JOptionPane.showMessageDialog(LoginFrame.this, "账号或密码错误！", "错误", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(LoginFrame.this, "数据库连接异常！请检查控制台。", "错误", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new LoginFrame().setVisible(true);
        });
    }
}