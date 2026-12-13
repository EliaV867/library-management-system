package com.library.ui;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.CategoryLabelPositions;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.data.category.DefaultCategoryDataset;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class Top10Panel extends JPanel {
    public Top10Panel() {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("📊 图书借阅排行榜 (Top 10)");
        title.setFont(new Font("微软雅黑", Font.BOLD, 20));
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));
        add(title, BorderLayout.NORTH);

        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        splitPane.setResizeWeight(0.5);

        String[] columns = {"排名", "图书名称", "借阅次数"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        JTable table = new JTable(model);
        table.setRowHeight(30);
        JScrollPane scrollPane = new JScrollPane(table);
        splitPane.setTopComponent(scrollPane);

        DefaultCategoryDataset dataset = new DefaultCategoryDataset();

        String sql = "SELECT book_name, COUNT(*) as borrow_count FROM borrow_records " +
                     "GROUP BY book_name ORDER BY borrow_count DESC LIMIT 10";
        
        try (Connection conn = com.library.util.DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            int rank = 1;
            while (rs.next()) {
                String bookName = rs.getString("book_name");
                int count = rs.getInt("borrow_count");
                model.addRow(new Object[]{rank++, bookName, count});
                dataset.addValue(count, "借阅量", bookName);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "查询失败：" + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }

        JFreeChart chart = ChartFactory.createBarChart(
                "Top 10 热门图书", "图书名称", "借阅次数", dataset
        );
        chart.getTitle().setFont(new Font("微软雅黑", Font.BOLD, 16));
        CategoryPlot plot = chart.getCategoryPlot();
        plot.getDomainAxis().setLabelFont(new Font("微软雅黑", Font.PLAIN, 12));
        plot.getRangeAxis().setLabelFont(new Font("微软雅黑", Font.PLAIN, 12));
        plot.getDomainAxis().setCategoryLabelPositions(CategoryLabelPositions.UP_45);
        
        ChartPanel chartPanel = new ChartPanel(chart);
        splitPane.setBottomComponent(chartPanel);

        add(splitPane, BorderLayout.CENTER);
    }
}