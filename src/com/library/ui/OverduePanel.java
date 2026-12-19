package com.library.ui;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.sql.*;

import static com.library.ui.UIComponentFactory.*;

public class OverduePanel extends JPanel {

    private final DefaultTableModel model;
    private final JTable table;

    public OverduePanel() {
        setLayout(new BorderLayout(0, 12));
        setOpaque(false);

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);

        JLabel label = new JLabel("⚠️ 当前逾期未还名单");
        label.setFont(FONT_SECTION);
        label.setForeground(TEXT);
        top.add(label, BorderLayout.WEST);

        JButton refreshBtn = createButton("刷新数据");
        refreshBtn.addActionListener(e -> loadData());
        top.add(refreshBtn, BorderLayout.EAST);

        add(top, BorderLayout.NORTH);

        String[] cols = {"记录ID", "借阅人", "书名", "应还日期", "逾期天数"};
        model = new DefaultTableModel(new Object[0][0], cols) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        styleTable(table);

        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getViewport().setBackground(CARD);

        RoundedPanel wrap = new RoundedPanel(16, CARD);
        wrap.setLayout(new BorderLayout());
        wrap.setBorder(new EmptyBorder(8, 8, 8, 8));
        wrap.add(sp);
        add(wrap, BorderLayout.CENTER);

        loadData();
    }

    private void styleTable(JTable table) {
        table.setFont(FONT_BODY);
        table.setForeground(TEXT);
        table.setRowHeight(44);
        table.setShowGrid(false);
        table.setSelectionBackground(BLUE_BG);
        table.setFillsViewportHeight(true);

        JTableHeader th = table.getTableHeader();
        th.setFont(FONT_BOLD);
        th.setForeground(SUB);
        th.setBackground(CARD);
        th.setBorder(new MatteBorder(0, 0, 1, 0, LINE));
        th.setPreferredSize(new Dimension(0, 36));
    }

    private void loadData() {
        model.setRowCount(0);
        String sql =
            "SELECT br.borrow_id, rd.name, b.title, br.due_date, " +
            "DATEDIFF(CURRENT_DATE, br.due_date) AS overdue_days " +
            "FROM borrow_record br " +
            "JOIN reader rd ON br.reader_id = rd.reader_id " +
            "JOIN book b ON br.book_id = b.book_id " +
            "WHERE br.return_date IS NULL AND br.due_date < CURRENT_DATE " +
            "ORDER BY overdue_days DESC";

        try (Connection conn = com.library.util.DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("borrow_id"),
                    rs.getString("name"),
                    rs.getString("title"),
                    rs.getDate("due_date"),
                    rs.getInt("overdue_days") + " 天"
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
            model.addRow(new Object[]{"-", "暂无逾期数据或缺少表", "-", "-", "-"});
        }
    }
}