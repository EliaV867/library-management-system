package com.library.ui;

import javax.swing.*;
import java.awt.*;

public class LibrarySystemApp {

    public static void main(String[] args) {
        // 1. 统一全局 UI 风格（满足任务2）
        // 设置全局字体为微软雅黑
        Font globalFont = new Font("微软雅黑", Font.PLAIN, 14);
        UIManager.put("Button.font", globalFont);
        UIManager.put("Label.font", globalFont);
        UIManager.put("Table.font", globalFont);
        UIManager.put("TableHeader.font", globalFont);
        UIManager.put("OptionPane.messageFont", globalFont);
        UIManager.put("OptionPane.buttonFont", globalFont);
        UIManager.put("TextField.font", globalFont);
        UIManager.put("PasswordField.font", globalFont);
        UIManager.put("ComboBox.font", globalFont);
        
        // 尝试设置系统原生的外观 (Windows下看起来更现代)
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        // 2. 启动登录界面
        SwingUtilities.invokeLater(() -> {
            // 如果你已经有了 LoginFrame 这个类，直接使用下面这行：
            LoginFrame loginFrame = new LoginFrame();
            loginFrame.setVisible(true);
            
        });
    }
}