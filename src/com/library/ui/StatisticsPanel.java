package com.library.ui;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.sql.*;

import static com.library.ui.UIComponentFactory.*;

/**
 * 借阅数量统计（按时间段、按分类分组）
 */
public class StatisticsPanel extends JPanel {

    private final DefaultTableModel timeModel;
    private final DefaultTableModel catModel;

    public StatisticsPanel() {
        setLayout(new GridLayout(2, 1, 0, 14));
        setOpaque(false);

        // 上部：按时间段（按月统计）
        JPanel timePanel = new JPanel(new BorderLayout(0, 8));
        timePanel.setOpaque(false);
        JLabel l1 = new JLabel("📅 按时间段统计（近 12 个月借阅量）");
        l1.setFont(FONT_SECTION);
        l1.setForeground(TEXT);
        timePanel.add(l1, BorderLayout.NORTH);

        timeModel = new DefaultTableModel(new Object[0][0], new String[]{"月份", "借阅数量"}) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable timeTable = new JTable(timeModel);
        styleTable(timeTable);
        JScrollPane sp1 = new JScrollPane(timeTable);
        sp1.setBorder(BorderFactory.createEmptyBorder());
        sp1.getViewport().setBackground(CARD);

        RoundedPanel wrap1 = new RoundedPanel(16, CARD);
        wrap1.setLayout(new BorderLayout());
        wrap1.setBorder(new EmptyBorder(8, 8, 8, 8));
        wrap1.add(sp1);
        timePanel.add(wrap1, BorderLayout.CENTER);
        add(timePanel);

        // 下部：按分类分组统计
        JPanel catPanel = new JPanel(new BorderLayout(0, 8));
        catPanel.setOpaque(false);
        JLabel l2 = new JLabel("📂 按分类分组统计");
        l2.setFont(FONT_SECTION);
        l2.setForeground(TEXT);
        catPanel.add(l2, BorderLayout.NORTH);

        catModel = new DefaultTableModel(new Object[0][0], new String[]{"分类ID", "借阅数量"}) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable catTable = new JTable(catModel);
        styleTable(catTable);
        JScrollPane sp2 = new JScrollPane(catTable);
        sp2.setBorder(BorderFactory.createEmptyBorder());
        sp2.getViewport().setBackground(CARD);

        RoundedPanel wrap2 = new RoundedPanel(16, CARD);
        wrap2.setLayout(new BorderLayout());
        wrap2.setBorder(new EmptyBorder(8, 8, 8, 8));
        wrap2.add(sp2);
        catPanel.add(wrap2, BorderLayout.CENTER);
        add(catPanel);

        loadData();
    }

    private void styleTable(JTable table) {
        table.setFont(FONT_BODY);
        table.setForeground(TEXT);
        table.setRowHeight(38);
        table.setShowGrid(false);
        table.setFillsViewportHeight(true);
        JTableHeader th = table.getTableHeader();
        th.setFont(FONT_BOLD);
        th.setForeground(SUB);
        th.setBackground(CARD);
        th.setBorder(new MatteBorder(0, 0, 1, 0, LINE));
    }

    private void loadData() {
        // 按时间段
        String sqlTime =
            "SELECT DATE_FORMAT(borrow_time, '%Y-%m') AS ym, COUNT(*) AS cnt " +
            "FROM borrow_record " +
            "WHERE borrow_time >= DATE_SUB(NOW(), INTERVAL 12 MONTH) " +
            "GROUP BY ym ORDER BY ym";

        // 按分类（若 book 表有 category_id）
        String sqlCat =
            "SELECT IFNULL(b.category_id, '未分类') AS cat, COUNT(*) AS cnt " +
            "FROM borrow_record r JOIN book b ON r.book_id = b.book_id " +
            "GROUP BY b.category_id ORDER BY cnt DESC";

        try (Connection conn = com.library.util.DBUtil.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(sqlTime);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    timeModel.addRow(new Object[]{ rs.getString("ym"), rs.getInt("cnt") });
                }
            }
            try (PreparedStatement ps = conn.prepareStatement(sqlCat);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    catModel.addRow(new Object[]{ rs.getString("cat"), rs.getInt("cnt") });
                }
            }
        } catch (SQLException e) {
            timeModel.addRow(new Object[]{"暂无数据", "-"});
            catModel.addRow(new Object[]{"暂无数据", "-"});
        }
    }
}