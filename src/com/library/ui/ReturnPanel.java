package com.library.ui;

import javax.swing.*;
import com.library.service.BorrowService;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class ReturnPanel extends JPanel {
    private JTextField borrowIdField;
    private JButton returnButton;
    private JTextArea resultArea;
    private BorrowService borrowService;

    public ReturnPanel() {
        borrowService = new BorrowService();
        initUI();
    }

    private void initUI() {
        setLayout(null);

        JLabel label = new JLabel("借阅编号：");
        label.setBounds(30, 30, 80, 25);
        add(label);

        borrowIdField = new JTextField();
        borrowIdField.setBounds(110, 30, 150, 25);
        add(borrowIdField);

        returnButton = new JButton("归还图书");
        returnButton.setBounds(280, 30, 110, 25);
        add(returnButton);

        resultArea = new JTextArea();
        resultArea.setBounds(30, 80, 400, 200);
        resultArea.setEditable(false);
        add(resultArea);

        returnButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                returnBook();
            }
        });
    }

    private void returnBook() {
        String text = borrowIdField.getText().trim();

        if (text.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请输入借阅编号");
            return;
        }

        try {
            Integer borrowId = Integer.parseInt(text);
            String result = borrowService.returnBook(borrowId);
            resultArea.setText(result);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "借阅编号必须是数字");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "归还失败：" + e.getMessage());
        }
    }
}
