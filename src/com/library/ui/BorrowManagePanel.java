package com.library.ui;

import com.library.dao.BorrowRecordDao;
import com.library.entity.BorrowRecord;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * 管理员端：借阅管理（成员3）
 * 1 借阅登记：输入读者编号 + 图书 ISBN，生成借阅记录并扣库存（事务保证）
 * 2 续借：判断续借次数后顺延应还日期
 * 3 还书：回补库存
 * 4 借阅记录查询：按读者 / 图书 / 借阅日期区间 / 状态查询
 */
public class BorrowManagePanel extends JPanel {

    private final BorrowRecordDao borrowDao = new BorrowRecordDao();

    // 借书区
    private final JTextField readerNoField = new JTextField(12);
    private final JTextField isbnField = new JTextField(16);

    // 查询区
    private final JTextField qReaderField = new JTextField(10);
    private final JTextField qBookField = new JTextField(10);
    private final JTextField qStartField = new JTextField("", 9);
    private final JTextField qEndField = new JTextField("", 9);
    private final JComboBox<String> qStatusBox = new JComboBox<>(
            new String[]{"全部", "在借(borrowed)", "逾期(overdue)", "已还(returned)"});

    private final DefaultTableModel model;
    private final JTable table;
    private final JLabel tipLabel = new JLabel(" ");

    private static final String[] COLUMNS = {
            "记录号", "读者编号", "读者姓名", "ISBN", "书名",
            "借阅日期", "应还日期", "归还日期", "续借次数", "状态"
    };

    public BorrowManagePanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        // ---- 北：借书登记 + 条件查询 ----
        JPanel north = new JPanel(new BorderLayout(6, 6));

        JPanel borrowPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        borrowPanel.setBorder(BorderFactory.createTitledBorder("借阅登记"));
        borrowPanel.add(new JLabel("读者编号："));
        borrowPanel.add(readerNoField);
        borrowPanel.add(new JLabel("图书 ISBN："));
        borrowPanel.add(isbnField);
        JButton borrowBtn = new JButton("借书登记");
        borrowPanel.add(borrowBtn);
        north.add(borrowPanel, BorderLayout.NORTH);

        JPanel queryPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        queryPanel.setBorder(BorderFactory.createTitledBorder("借阅记录查询"));
        queryPanel.add(new JLabel("读者："));
        queryPanel.add(qReaderField);
        queryPanel.add(new JLabel("图书："));
        queryPanel.add(qBookField);
        queryPanel.add(new JLabel("借阅日期从："));
        queryPanel.add(qStartField);
        queryPanel.add(new JLabel("到："));
        queryPanel.add(qEndField);
        queryPanel.add(new JLabel("状态："));
        queryPanel.add(qStatusBox);
        JButton queryBtn = new JButton("查询");
        JButton resetBtn = new JButton("重置");
        queryPanel.add(queryBtn);
        queryPanel.add(resetBtn);
        north.add(queryPanel, BorderLayout.CENTER);

        add(north, BorderLayout.NORTH);

        // ---- 中：表格 ----
        model = new DefaultTableModel(COLUMNS, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(model);
        table.setRowHeight(24);
        table.getTableHeader().setReorderingAllowed(false);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // ---- 南：操作按钮 + 提示 ----
        JPanel south = new JPanel(new BorderLayout(6, 4));
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        JButton renewBtn = new JButton("续借");
        JButton returnBtn = new JButton("还书");
        JButton refreshBtn = new JButton("刷新");
        btnPanel.add(renewBtn);
        btnPanel.add(returnBtn);
        btnPanel.add(refreshBtn);
        south.add(btnPanel, BorderLayout.NORTH);
        south.add(tipLabel, BorderLayout.SOUTH);
        add(south, BorderLayout.SOUTH);

        // ---- 事件 ----
        borrowBtn.addActionListener(e -> onBorrow());
        queryBtn.addActionListener(e -> loadRecords());
        resetBtn.addActionListener(e -> {
            qReaderField.setText("");
            qBookField.setText("");
            qStartField.setText("");
            qEndField.setText("");
            qStatusBox.setSelectedIndex(0);
            loadRecords();
        });
        refreshBtn.addActionListener(e -> loadRecords());
        renewBtn.addActionListener(e -> onRenew());
        returnBtn.addActionListener(e -> onReturn());
        isbnField.addActionListener(e -> onBorrow());

        loadRecords();
    }

    /** 借书登记 */
    private void onBorrow() {
        String readerNo = readerNoField.getText().trim();
        String isbn = isbnField.getText().trim();
        if (readerNo.isEmpty() || isbn.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请填写读者编号和图书 ISBN");
            return;
        }
        try {
            BorrowRecord rec = borrowDao.borrowBook(readerNo, isbn);
            loadRecords();
            readerNoField.setText("");
            isbnField.setText("");
            JOptionPane.showMessageDialog(this,
                    "借书成功！\n记录号：" + rec.getBorrowId()
                            + "\n读者：" + rec.getReaderNo()
                            + "\n书名：" + rec.getTitle()
                            + "\n借阅日期：" + rec.getBorrowDate()
                            + "\n应还日期：" + rec.getDueDate());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "借书失败", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** 查询数据库并刷新表格 */
    public void loadRecords() {
        try {
            borrowDao.refreshOverdue();
            LocalDate start = parseDate(qStartField.getText(), "借阅日期起始");
            LocalDate end = parseDate(qEndField.getText(), "借阅日期结束");
            String status = statusValue();

            List<BorrowRecord> records = borrowDao.search(
                    qReaderField.getText(), qBookField.getText(), start, end, status);
            model.setRowCount(0);
            for (BorrowRecord r : records) {
                model.addRow(new Object[]{
                        r.getBorrowId(),
                        r.getReaderNo(),
                        r.getReaderName(),
                        r.getIsbn(),
                        r.getTitle(),
                        r.getBorrowDate(),
                        r.getDueDate(),
                        r.getReturnDate() == null ? "-" : r.getReturnDate().toString(),
                        r.getRenewCount(),
                        statusLabel(r.getStatus())
                });
            }
            tipLabel.setText("共 " + records.size() + " 条记录");
        } catch (Exception ex) {
            tipLabel.setText("查询失败：" + ex.getMessage());
        }
    }

    private LocalDate parseDate(String text, String fieldName) throws Exception {
        if (text == null || text.trim().isEmpty()) return null;
        try {
            return LocalDate.parse(text.trim());
        } catch (DateTimeParseException e) {
            throw new Exception(fieldName + "格式应为 yyyy-MM-dd，例如 2026-12-01");
        }
    }

    private String statusValue() {
        int idx = qStatusBox.getSelectedIndex();
        switch (idx) {
            case 1: return "borrowed";
            case 2: return "overdue";
            case 3: return "returned";
            default: return null;
        }
    }

    private String statusLabel(String status) {
        if ("overdue".equals(status)) return "逾期";
        if ("returned".equals(status)) return "已还";
        return "在借";
    }

    /** 当前选中记录的记录号 */
    private Integer selectedBorrowId() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "请先在列表中选中一条借阅记录");
            return null;
        }
        return (Integer) model.getValueAt(row, 0);
    }

    private void onRenew() {
        Integer id = selectedBorrowId();
        if (id == null) return;
        try {
            BorrowRecord r = borrowDao.renew(id);
            loadRecords();
            JOptionPane.showMessageDialog(this,
                    "续借成功！《" + r.getTitle() + "》应还日期顺延至 " + r.getDueDate()
                            + "（已续借 " + r.getRenewCount() + " 次）");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "续借失败", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onReturn() {
        Integer id = selectedBorrowId();
        if (id == null) return;
        int opt = JOptionPane.showConfirmDialog(this, "确认归还这条借阅记录吗？", "确认还书",
                JOptionPane.OK_CANCEL_OPTION);
        if (opt != JOptionPane.OK_OPTION) return;
        try {
            borrowDao.returnBook(id);
            loadRecords();
            JOptionPane.showMessageDialog(this, "还书成功，库存已回补");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "还书失败", JOptionPane.ERROR_MESSAGE);
        }
    }
}
