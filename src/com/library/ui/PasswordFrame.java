package com.library.ui;

import com.library.dao.UserDao;
import javax.swing.*;
import java.awt.*;

public class PasswordFrame extends JFrame {
    private String currentUsername;

    // 传入当前登录的用户名，才知道要改谁的密码
    public PasswordFrame(String username) {
        this.currentUsername = username;
        
        setTitle("修改密码");
        setSize(350, 250);
        setLocationRelativeTo(null);
        setLayout(null);

        JLabel oldLabel = new JLabel("新密码:");
        oldLabel.setBounds(50, 40, 60, 25);
        add(oldLabel);

        JPasswordField newPassField = new JPasswordField();
        newPassField.setBounds(120, 40, 150, 25);
        add(newPassField);

        JLabel confirmLabel = new JLabel("确认密码:");
        confirmLabel.setBounds(50, 80, 60, 25);
        add(confirmLabel);

        JPasswordField confirmPassField = new JPasswordField();
        confirmPassField.setBounds(120, 80, 150, 25);
        add(confirmPassField);

        JButton saveBtn = new JButton("确认修改");
        saveBtn.setBounds(120, 130, 100, 30);
        add(saveBtn);

        // 点击保存逻辑
        saveBtn.addActionListener(e -> {
            String newPass = new String(newPassField.getPassword()).trim();
            String confirmPass = new String(confirmPassField.getPassword()).trim();

            if (newPass.isEmpty() || !newPass.equals(confirmPass)) {
                JOptionPane.showMessageDialog(this, "密码为空或两次输入不一致！");
                return;
            }

            UserDao userDao = new UserDao();
            if (userDao.updatePassword(currentUsername, newPass)) {
                JOptionPane.showMessageDialog(this, "密码修改成功，请重新登录！");
                this.dispose();
                // 回到登录界面（暂时简单处理，直接关闭当前窗口）
            } else {
                JOptionPane.showMessageDialog(this, "修改失败，请联系管理员。");
            }
        });
    }
}