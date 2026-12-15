package com.library.ui;

import javax.swing.*;
import java.awt.*;

public class LibrarySystemApp {

    public static void main(String[] args) {
    	// 1. 全局统一样式（引用 UIComponentFactory 的字体常量）
    	Font globalFont = new Font(UIComponentFactory.FONT_NAME, Font.PLAIN, 13);
    	UIManager.put("Button.font", UIComponentFactory.GLOBAL_FONT);
    	UIManager.put("Label.font", UIComponentFactory.GLOBAL_FONT);
    	UIManager.put("Table.font", UIComponentFactory.GLOBAL_FONT);
    	UIManager.put("TableHeader.font", UIComponentFactory.FONT_BOLD);
    	UIManager.put("OptionPane.messageFont", UIComponentFactory.GLOBAL_FONT);
    	UIManager.put("OptionPane.buttonFont", UIComponentFactory.GLOBAL_FONT);
    	UIManager.put("TextField.font", UIComponentFactory.GLOBAL_FONT);
    	UIManager.put("PasswordField.font", UIComponentFactory.GLOBAL_FONT);
    	UIManager.put("ComboBox.font", UIComponentFactory.GLOBAL_FONT);
        // 2. 系统原生外观
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        // 3. 启动登录界面
        SwingUtilities.invokeLater(() -> {
            LoginFrame loginFrame = new LoginFrame();
            loginFrame.setVisible(true);
        });
    }
}