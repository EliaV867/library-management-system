package com.library.ui;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.sql.*;

import static com.library.ui.UIComponentFactory.*;

/**
 * 逾期未还读者名单统计
 */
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
        	    "SELECT r.record_id, u.username, b.title, r.due_time, " +
        	    "DATEDIFF(NOW(), r.due_time) AS overdue_days " +
        	    "FROM borrow_record r " +
        	    "JOIN `user` u ON r.user_id = u.user_id " +
        	    "JOIN book b ON r.book_id = b.book_id " +
        	    "WHERE r.return_time IS NULL AND r.due_time < NOW() " +
        	    "ORDER BY overdue_days DESC";
        try (Connection conn = com.library.util.DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("record_id"),
                    rs.getString("username"),
                    rs.getString("title"),
                    rs.getTimestamp("due_time"),
                    rs.getInt("overdue_days") + " 天"
                });
            }
        } catch (SQLException e) {
            model.addRow(new Object[]{"-", "暂无逾期数据或缺少表", "-", "-", "-"});
        }
    }
}