package com.library.ui;

import javax.swing.*;
import com.library.dao.BorrowDAO;
import com.library.service.BorrowService;
import com.library.util.DBUtil;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;

public class ReaderSelfPanel extends JPanel {
    private JTextField readerIdField;
    private JTextField bookIdField;
    private JButton loginButton;
    private JButton queryButton;
    private JButton reserveButton;
    private JTextArea resultArea;
    
    private BorrowService borrowService;
    private BorrowDAO borrowDAO;

    public ReaderSelfPanel() {
        borrowService = new BorrowService();
        borrowDAO = new BorrowDAO();
        initUI();
    }

    private void initUI() {
        setLayout(null);

        JLabel readerLabel = new JLabel("读者编号：");
        readerLabel.setBounds(30, 20, 80, 25);
        add(readerLabel);

        readerIdField = new JTextField();
        readerIdField.setBounds(110, 20, 150, 25);
        add(readerIdField);

        loginButton = new JButton("登录");
        loginButton.setBounds(280, 20, 90, 25);
        add(loginButton);

        JLabel bookLabel = new JLabel("图书编号：");
        bookLabel.setBounds(30, 60, 80, 25);
        add(bookLabel);

        bookIdField = new JTextField();
        bookIdField.setBounds(110, 60, 150, 25);
        add(bookIdField);

        queryButton = new JButton("查询库存");
        queryButton.setBounds(280, 60, 100, 25);
        add(queryButton);

        reserveButton = new JButton("预约图书");
        reserveButton.setBounds(390, 60, 100, 25);
        add(reserveButton);

        resultArea = new JTextArea();
        resultArea.setBounds(30, 100, 460, 220);
        resultArea.setEditable(false);
        add(resultArea);

        loginButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                login();
            }
        });

        queryButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                queryBook();
            }
        });

        reserveButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                reserveBook();
            }
        });
    }

    private void login() {
        String text = readerIdField.getText().trim();
        if (text.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请输入读者编号");
            return;
        }
        try {
            Integer.parseInt(text);
            resultArea.setText("读者编号：" + text + "\n登录成功，您可以查询库存或预约图书。");
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "读者编号必须是数字");
        }
    }

    private void queryBook() {
        String text = bookIdField.getText().trim();
        if (text.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请输入图书编号");
            return;
        }
        try {
            Integer bookId = Integer.parseInt(text);
            Connection conn = DBUtil.getConnection();
            int stock = borrowDAO.getBookStock(conn, bookId);
            DBUtil.close(conn, null);

            if (stock > 0) {
                resultArea.setText("图书编号：" + bookId + "\n当前库存：" + stock + " 本，可直接借阅。");
            } else {
                resultArea.setText("图书编号：" + bookId + "\n当前库存：0 本，可以点击预约。");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "查询失败：" + e.getMessage());
        }
    }

    private void reserveBook() {
        String readerText = readerIdField.getText().trim();
        String bookText = bookIdField.getText().trim();

        if (readerText.isEmpty() || bookText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请输入读者编号和图书编号");
            return;
        }

        try {
            Integer readerId = Integer.parseInt(readerText);
            Integer bookId = Integer.parseInt(bookText);
            
            // 调用 Service 层写好的预约业务
            String result = borrowService.reserveBook(readerId, bookId);
            resultArea.setText(result);
            
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "编号必须是数字");
        }
    }
}
