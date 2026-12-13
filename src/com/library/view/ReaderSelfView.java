package com.library.view;

import javax.swing.*;
import com.library.service.BorrowService;
import com.library.entity.FineRecord;
import java.util.List;

public class ReaderSelfView extends JFrame {
    // 业务对象
    private BorrowService borrowService = new BorrowService();

    public ReaderSelfView(){
        setTitle("读者自助：归还图书、查询罚款、缴费");
        setSize(450,300);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        initUI();
    }

    private void initUI(){
        JPanel panel = new JPanel();
        panel.setLayout(null);

        // 借阅编号（归还）
        JLabel lblBorrowId = new JLabel("借阅编号：");
        lblBorrowId.setBounds(30,30,80,25);
        JTextField txtBorrowId = new JTextField();
        txtBorrowId.setBounds(110,30,180,25);

        JButton btnReturn = new JButton("归还图书");
        btnReturn.setBounds(300,30,100,25);
        btnReturn.addActionListener(e -> {
            String input = txtBorrowId.getText().trim();
            try{
                int borrowId = Integer.parseInt(input);
                String msg = borrowService.returnBook(borrowId);
                JOptionPane.showMessageDialog(this, msg);
            }catch (NumberFormatException ex){
                JOptionPane.showMessageDialog(this, "请输入正确数字！");
            }
        });

        // 读者编号（查罚款）
        JLabel lblReaderId = new JLabel("读者编号：");
        lblReaderId.setBounds(30,80,80,25);
        JTextField txtReaderId = new JTextField();
        txtReaderId.setBounds(110,80,180,25);

        // 查询罚款按钮（只写这一次！）
        JButton btnQueryFine = new JButton("查询我的罚款");
        btnQueryFine.setBounds(300,80,100,25);
        btnQueryFine.addActionListener(e -> {
            String input = txtReaderId.getText().trim();
            if(input.isEmpty()){
                JOptionPane.showMessageDialog(this,"请输入读者编号");
                return;
            }
            try{
                // 先转成 int
                int readerId = Integer.parseInt(input);
                // 再传进去
                List<FineRecord> list = borrowService.getMyFines(readerId);
                if(list.isEmpty()){
                    JOptionPane.showMessageDialog(this,"暂无罚款记录");
                }else{
                    StringBuilder sb = new StringBuilder();
                    for(FineRecord f : list){
                        sb.append("罚款ID：").append(f.getFineId())
                          .append("，金额：").append(f.getFineAmount())
                          .append("，是否缴费：").append(f.getIsPaid()==1?"已缴费":"未缴费")
                          .append("\n");
                    }
                    JOptionPane.showMessageDialog(this,sb.toString());
                }
            }catch (NumberFormatException ex){
                JOptionPane.showMessageDialog(this, "请输入正确读者编号！");
            }
        });


        // 罚款编号（缴费）
        JLabel lblFineId = new JLabel("罚款编号：");
        lblFineId.setBounds(30,130,80,25);
        JTextField txtFineId = new JTextField();
        txtFineId.setBounds(110,130,180,25);

        JButton btnPay = new JButton("缴费");
        btnPay.setBounds(300,130,100,25);
        btnPay.addActionListener(e -> {
            String input = txtFineId.getText().trim();
            try{
                int fineId = Integer.parseInt(input);
                String msg = borrowService.payFine(fineId);
                JOptionPane.showMessageDialog(this, msg);
            }catch (NumberFormatException ex){
                JOptionPane.showMessageDialog(this, "请输入正确数字！");
            }
        });

        // 统一加到面板，不要重复 add
        panel.add(lblBorrowId);
        panel.add(txtBorrowId);
        panel.add(btnReturn);

        panel.add(lblReaderId);
        panel.add(txtReaderId);
        panel.add(btnQueryFine);

        panel.add(lblFineId);
        panel.add(txtFineId);
        panel.add(btnPay);

        add(panel);
    }

    public static void main(String[] args) {
        new ReaderSelfView().setVisible(true);
    }
}
