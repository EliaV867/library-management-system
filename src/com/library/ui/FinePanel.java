package com.library.ui;

import javax.swing.*;
import com.library.entity.FineRecord;
import com.library.service.BorrowService;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

public class FinePanel extends JPanel {
    private JTextField readerIdField;
    private JTextField fineIdField;
    private JButton queryButton;
    private JButton payButton;
    private JTextArea resultArea;
    private BorrowService borrowService;

    public FinePanel() {
        borrowService = new BorrowService();
        initUI();
    }

    private void initUI() {
        setLayout(null);

        JLabel label1 = new JLabel("读者编号：");
        label1.setBounds(30, 30, 80, 25);
        add(label1);

        readerIdField = new JTextField();
        readerIdField.setBounds(110, 30, 100, 25);
        add(readerIdField);

        queryButton = new JButton("查询罚款");
        queryButton.setBounds(220, 30, 100, 25);
        add(queryButton);

        JLabel label2 = new JLabel("罚款编号：");
        label2.setBounds(30, 70, 80, 25);
        add(label2);

        fineIdField = new JTextField();
        fineIdField.setBounds(110, 70, 100, 25);
        add(fineIdField);

        payButton = new JButton("缴费");
        payButton.setBounds(220, 70, 100, 25);
        add(payButton);

        resultArea = new JTextArea();
        resultArea.setBounds(30, 110, 420, 200);
        resultArea.setEditable(false);
        add(resultArea);

        queryButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                queryFine();
            }
        });

        payButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                payFine();
            }
        });
    }

    // 查询罚款
    private void queryFine() {
        String readerIdText = readerIdField.getText().trim();
        if (readerIdText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请输入读者编号");
            return;
        }

        try {
            Integer readerId = Integer.parseInt(readerIdText);
            List<FineRecord> list = borrowService.getMyFines(readerId);
            
            if (list.isEmpty()) {
                resultArea.setText("该读者暂无罚款记录。");
                return;
            }

            StringBuilder sb = new StringBuilder();
            sb.append("读者 ").append(readerId).append(" 的罚款记录如下：\n\n");
            for (FineRecord f : list) {
                sb.append("罚款编号: ").append(f.getFineId())
                  .append(" | 逾期天数: ").append(f.getOverdueDays())
                  .append(" | 金额: ").append(f.getFineAmount())
                  .append("元 | 状态: ").append(f.getIsPaid() == 1 ? "已缴费" : "未缴费")
                  .append("\n");
            }
            resultArea.setText(sb.toString());

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "读者编号必须是数字");
        }
    }

    // 缴费
    private void payFine() {
        String fineIdText = fineIdField.getText().trim();
        if (fineIdText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请输入需要缴费的罚款编号");
            return;
        }

        try {
            Integer fineId = Integer.parseInt(fineIdText);
            String result = borrowService.payFine(fineId);
            JOptionPane.showMessageDialog(this, result);
            // 缴费成功后，如果读者编号有填，顺便重新查一下刷新列表
            if (!readerIdField.getText().trim().isEmpty()) {
                queryFine();
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "罚款编号必须是数字");
        }
    }
}

