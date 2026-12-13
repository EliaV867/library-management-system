package com.library.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class UIComponentFactory {
    public static final Color PRIMARY_COLOR = new Color(0, 122, 204); 
    public static final Color HOVER_COLOR = new Color(28, 145, 230);   
    public static final Color BG_COLOR = new Color(245, 247, 250);     
    public static final Font GLOBAL_FONT = new Font("微软雅黑", Font.PLAIN, 14);

    public static JButton createPrimaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(GLOBAL_FONT);
        btn.setForeground(Color.WHITE);
        btn.setBackground(PRIMARY_COLOR);
        btn.setFocusPainted(false); 
        btn.setBorderPainted(false); 
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR)); 
        btn.setPreferredSize(new Dimension(120, 35)); 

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

    public static JButton createButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(GLOBAL_FONT);
        btn.setFocusPainted(false);
        btn.setBackground(Color.WHITE);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }
}