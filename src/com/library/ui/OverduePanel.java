package com.library.ui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class OverduePanel extends JPanel {
    private DefaultTableModel model;
    private JTable table;

    public OverduePanel() {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("⚠️ 逾期未还名单");
        title.setFont(new Font("微软雅黑", Font.BOLD, 20));
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));
        add(title, BorderLayout.NORTH);

        String[] columns = {"读者姓名", "图书名称", "借阅日期", "应还日期", "逾期天数"};
        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; 
            }
        };
        table = new JTable(model);
        table.setRowHeight(30);
        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton refreshBtn = UIComponentFactory.createButton("刷新数据");
        JButton notifyBtn = UIComponentFactory.createButton("发送催还通知");
        bottomPanel.add(refreshBtn);
        bottomPanel.add(notifyBtn);
        add(bottomPanel, BorderLayout.SOUTH);

        loadData();

        refreshBtn.addActionListener(e -> loadData());
        notifyBtn.addActionListener(e -> {
            if (table.getSelectedRow() == -1) {
                JOptionPane.showMessageDialog(this, "请先选择一条记录！", "提示", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String readerName = (String) model.getValueAt(table.getSelectedRow(), 0);
            JOptionPane.showMessageDialog(this, "已向读者【" + readerName + "】发送催还通知！");
        });
    }

    private void loadData() {
        model.setRowCount(0); 
        String sql = "SELECT reader_name, book_name, borrow_date, due_date, " +
                     "DATEDIFF(CURRENT_DATE, due_date) AS overdue_days " +
                     "FROM borrow_records " +
                     "WHERE return_date IS NULL AND due_date < CURRENT_DATE";
                     
        try (Connection conn = com.library.util.DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getString("reader_name"),
                    rs.getString("book_name"),
                    rs.getDate("borrow_date"),
                    rs.getDate("due_date"),
                    rs.getInt("overdue_days")
                });
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "查询失败：" + e.getMessage());
        }
    }
}