package com.library.ui;

import com.library.dao.BorrowRecordDao;
import com.library.entity.BorrowRecord;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * 读者端：我的借阅（成员3）
 * 展示当前读者的借阅记录，并支持在线续借。
 */
public class MyBorrowPanel extends JPanel {

    private final BorrowRecordDao borrowDao = new BorrowRecordDao();
    private final String readerNo;

    private final DefaultTableModel model;
    private final JTable table;
    private final JLabel tipLabel = new JLabel(" ");

    private static final String[] COLUMNS = {
            "记录号", "ISBN", "书名", "借阅日期", "应还日期", "归还日期", "续借次数", "状态"
    };

    public MyBorrowPanel(String readerNo) {
        this.readerNo = readerNo;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        top.add(new JLabel("我的读者编号：" + readerNo));
        JButton refreshBtn = new JButton("刷新");
        JButton renewBtn = new JButton("续借选中的书");
        top.add(refreshBtn);
        top.add(renewBtn);
        add(top, BorderLayout.NORTH);

        model = new DefaultTableModel(COLUMNS, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(model);
        table.setRowHeight(24);
        add(new JScrollPane(table), BorderLayout.CENTER);

        add(tipLabel, BorderLayout.SOUTH);

        refreshBtn.addActionListener(e -> loadRecords());
        renewBtn.addActionListener(e -> onRenew());

        loadRecords();
    }

    public void loadRecords() {
        try {
            borrowDao.refreshOverdue();
            List<BorrowRecord> records = borrowDao.listByReaderNo(readerNo);
            model.setRowCount(0);
            for (BorrowRecord r : records) {
                model.addRow(new Object[]{
                        r.getBorrowId(),
                        r.getIsbn(),
                        r.getTitle(),
                        r.getBorrowDate(),
                        r.getDueDate(),
                        r.getReturnDate() == null ? "-" : r.getReturnDate().toString(),
                        r.getRenewCount(),
                        statusLabel(r.getStatus())
                });
            }
            tipLabel.setText("共 " + records.size() + " 条借阅记录");
        } catch (Exception ex) {
            tipLabel.setText("加载失败：" + ex.getMessage());
        }
    }

    private String statusLabel(String status) {
        if ("overdue".equals(status)) return "逾期";
        if ("returned".equals(status)) return "已还";
        return "在借";
    }

    private void onRenew() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "请先选中一条借阅记录");
            return;
        }
        int borrowId = (Integer) model.getValueAt(row, 0);
        try {
            BorrowRecord r = borrowDao.renew(borrowId);
            loadRecords();
            JOptionPane.showMessageDialog(this,
                    "续借成功！《" + r.getTitle() + "》应还日期顺延至 " + r.getDueDate());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "续借失败", JOptionPane.ERROR_MESSAGE);
        }
    }
}
