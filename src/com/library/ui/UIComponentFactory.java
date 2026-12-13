package com.library.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class UIComponentFactory {

    // 1. 统一定义全局配色和字体（你可以改这里的 RGB 值换颜色）
    public static final Color PRIMARY_COLOR = new Color(0, 122, 204); // 主题蓝
    public static final Color HOVER_COLOR = new Color(28, 145, 230);   // 鼠标悬停时的浅蓝
    public static final Color BG_COLOR = new Color(245, 247, 250);     // 浅灰背景色
    public static final Font GLOBAL_FONT = new Font("微软雅黑", Font.PLAIN, 14);

    // 2. 创建主要按钮（带圆角、悬停变色效果）
    public static JButton createPrimaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(GLOBAL_FONT);
        btn.setForeground(Color.WHITE);
        btn.setBackground(PRIMARY_COLOR);
        btn.setFocusPainted(false); // 去除点击时的虚线框
        btn.setBorderPainted(false); // 去除默认边框
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR)); // 鼠标变成小手
        btn.setPreferredSize(new Dimension(120, 35)); // 统一下按钮大小

        // 添加鼠标悬停特效
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(HOVER_COLOR);
            }
            @Override
            public void mouseExited(MouseEvent e) {
                btn.setBackground(PRIMARY_COLOR);
            }
        });
        return btn;
    }

    // 3. 创建普通按钮
    public static JButton createButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(GLOBAL_FONT);
        btn.setFocusPainted(false);
        btn.setBackground(Color.WHITE);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }
}