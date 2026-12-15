package com.library.ui;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.sql.*;
import java.util.*;
import java.util.List;

import static com.library.ui.UIComponentFactory.*;

/**
 * 图书借阅排行榜 Top 10 热门书
 */
public class Top10Panel extends JPanel {

    private final DefaultTableModel model;
    private final JTable table;

    public Top10Panel() {
        setLayout(new BorderLayout(0, 12));
        setOpaque(false);

        // 顶部说明 + 刷新按钮
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);

        JLabel label = new JLabel("📚 借阅次数 Top 10 图书");
        label.setFont(FONT_SECTION);
        label.setForeground(TEXT);
        top.add(label, BorderLayout.WEST);

        JButton refreshBtn = createButton("刷新数据");
        refreshBtn.addActionListener(e -> loadData());
        top.add(refreshBtn, BorderLayout.EAST);

        add(top, BorderLayout.NORTH);

        // 表格
        String[] cols = {"排名", "书名", "作者", "借阅次数"};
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
        wrap.add(sp, BorderLayout.CENTER);
        add(wrap, BorderLayout.CENTER);

        loadData();
    }

    private void styleTable(JTable table) {
        table.setFont(FONT_BODY);
        table.setForeground(TEXT);
        table.setRowHeight(44);
        table.setShowGrid(false);
        table.setSelectionBackground(BLUE_BG);
        table.setSelectionForeground(TEXT);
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
            "SELECT b.title, b.author, COUNT(r.record_id) AS cnt " +
            "FROM borrow_record r JOIN book b ON r.book_id = b.book_id " +
            "GROUP BY b.book_id, b.title, b.author " +
            "ORDER BY cnt DESC LIMIT 10";

        try (Connection conn = com.library.util.DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            int rank = 1;
            while (rs.next()) {
                model.addRow(new Object[]{
                    "No." + rank++,
                    rs.getString("title"),
                    rs.getString("author"),
                    rs.getInt("cnt") + " 次"
                });
            }
        } catch (SQLException e) {
            // 如果缺少 borrow_record 表，给出友好提示
            model.addRow(new Object[]{"-", "暂无借阅统计数据（请确认 borrow_record 表）", "-", "-"});
        }
    }
}