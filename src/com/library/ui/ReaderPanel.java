package com.library.ui;

	import com.library.entity.FineRecord;
	import com.library.service.BorrowService;

	import javax.swing.*;
	import java.awt.*;
	import java.util.List;

	public class ReaderPanel extends JPanel {
	    private BorrowService borrowService = new BorrowService();

	    public ReaderPanel() {
	        setLayout(null);

	        // 借阅编号和归还按钮
	        JLabel lblBorrowId = new JLabel("借阅编号：");
	        lblBorrowId.setBounds(30, 30, 80, 25);

	        JTextField txtBorrowId = new JTextField();
	        txtBorrowId.setBounds(110, 30, 180, 25);

	        JButton btnReturn = new JButton("归还图书");
	        btnReturn.setBounds(300, 30, 100, 25);
	        btnReturn.addActionListener(e -> {
	            String input = txtBorrowId.getText().trim();
	            try {
	                int borrowId = Integer.parseInt(input);
	                String msg = borrowService.returnBook(borrowId);
	                JOptionPane.showMessageDialog(ReaderPanel.this, msg);
	            } catch (NumberFormatException ex) {
	                JOptionPane.showMessageDialog(ReaderPanel.this, "请输入正确数字！");
	            }
	        });

	        // 读者编号和查询罚款按钮
	        JLabel lblReaderId = new JLabel("读者编号：");
	        lblReaderId.setBounds(30, 80, 80, 25);

	        JTextField txtReaderId = new JTextField();
	        txtReaderId.setBounds(110, 80, 180, 25);

	        JButton btnQueryFine = new JButton("查询我的罚款");
	        btnQueryFine.setBounds(300, 80, 100, 25);
	        btnQueryFine.addActionListener(e -> {
	            String input = txtReaderId.getText().trim();

	            if (input.isEmpty()) {
	                JOptionPane.showMessageDialog(ReaderPanel.this, "请输入读者编号");
	                return;
	            }

	            try {
	                int readerId = Integer.parseInt(input);
	                List<FineRecord> list = borrowService.getMyFines(readerId);

	                if (list.isEmpty()) {
	                    JOptionPane.showMessageDialog(ReaderPanel.this, "暂无罚款记录");
	                    return;
	                }

	                StringBuilder sb = new StringBuilder();
	                for (FineRecord f : list) {
	                    sb.append("罚款ID：").append(f.getFineId())
	                      .append("，金额：").append(f.getFineAmount())
	                      .append("，是否缴费：")
	                      .append(f.getIsPaid() == 1 ? "已缴费" : "未缴费")
	                      .append("\n");
	                }

	                JOptionPane.showMessageDialog(ReaderPanel.this, sb.toString());
	            } catch (NumberFormatException ex) {
	                JOptionPane.showMessageDialog(ReaderPanel.this, "请输入正确读者编号！");
	            }
	        });

	        // 罚款编号和缴费按钮
	        JLabel lblFineId = new JLabel("罚款编号：");
	        lblFineId.setBounds(30, 130, 80, 25);

	        JTextField txtFineId = new JTextField();
	        txtFineId.setBounds(110, 130, 180, 25);

	        JButton btnPay = new JButton("缴费");
	        btnPay.setBounds(300, 130, 100, 25);
	        btnPay.addActionListener(e -> {
	            String input = txtFineId.getText().trim();
	            try {
	                int fineId = Integer.parseInt(input);
	                String msg = borrowService.payFine(fineId);
	                JOptionPane.showMessageDialog(ReaderPanel.this, msg);
	            } catch (NumberFormatException ex) {
	                JOptionPane.showMessageDialog(ReaderPanel.this, "请输入正确数字！");
	            }
	        });

	        add(lblBorrowId);
	        add(txtBorrowId);
	        add(btnReturn);

	        add(lblReaderId);
	        add(txtReaderId);
	        add(btnQueryFine);

	        add(lblFineId);
	        add(txtFineId);
	        add(btnPay);
	    }
	}
