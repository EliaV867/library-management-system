package com.library.ui;

import com.library.dao.ReaderDao;
import com.library.entity.Reader;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * 管理员端：读者信息管理（成员3）
 * 支持读者增删改查、借阅数量上限设置、冻结 / 解冻。
 */
public class ReaderManagePanel extends JPanel {

    private final ReaderDao readerDao = new ReaderDao();

    private final JTextField searchField = new JTextField(15);
    private final DefaultTableModel model;
    private final JTable table;
    private final JLabel tipLabel = new JLabel(" ");

    private static final String[] COLUMNS = {"ID", "读者编号", "姓名", "性别", "电话", "借阅上限", "在借", "状态"};

    public ReaderManagePanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        // 顶部：检索 + 操作按钮
        JPanel top = new JPanel(new BorderLayout(8, 8));

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        searchPanel.add(new JLabel("读者编号 / 姓名："));
        searchPanel.add(searchField);
        JButton searchBtn = new JButton("查询");
        JButton resetBtn = new JButton("重置");
        searchPanel.add(searchBtn);
        searchPanel.add(resetBtn);
        top.add(searchPanel, BorderLayout.NORTH);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        JButton addBtn = new JButton("新增读者");
        JButton editBtn = new JButton("修改读者");
        JButton maxBtn = new JButton("设置借阅上限");
        JButton freezeBtn = new JButton("冻结 / 解冻");
        JButton deleteBtn = new JButton("删除读者");
        JButton refreshBtn = new JButton("刷新");
        actionPanel.add(addBtn);
        actionPanel.add(editBtn);
        actionPanel.add(maxBtn);
        actionPanel.add(freezeBtn);
        actionPanel.add(deleteBtn);
        actionPanel.add(refreshBtn);
        top.add(actionPanel, BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);

        // 中间：表格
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

        // 底部：提示
        add(tipLabel, BorderLayout.SOUTH);

        // 事件
        searchBtn.addActionListener(e -> loadData());
        resetBtn.addActionListener(e -> { searchField.setText(""); loadData(); });
        refreshBtn.addActionListener(e -> loadData());
        addBtn.addActionListener(e -> onAdd());
        editBtn.addActionListener(e -> onEdit());
        maxBtn.addActionListener(e -> onSetMaxBorrow());
        freezeBtn.addActionListener(e -> onToggleStatus());
        deleteBtn.addActionListener(e -> onDelete());

        loadData();
    }

    /** 从数据库读取读者列表并刷新表格 */
    public void loadData() {
        try {
            List<Reader> readers = readerDao.list(searchField.getText());
            model.setRowCount(0);
            int totalOutstanding = 0;
            for (Reader r : readers) {
                int outstanding = readerDao.countOutstanding(r.getReaderId());
                totalOutstanding += outstanding;
                model.addRow(new Object[]{
                        r.getReaderId(),
                        r.getReaderNo(),
                        r.getName(),
                        r.getGender(),
                        r.getPhone(),
                        r.getMaxBorrow(),
                        outstanding,
                        r.isFrozen() ? "冻结" : "正常"
                });
            }
            tipLabel.setText("共 " + readers.size() + " 位读者，当前在借合计 " + totalOutstanding + " 本");
        } catch (Exception ex) {
            tipLabel.setText("加载失败：" + ex.getMessage());
        }
    }

    /** 取当前选中的读者，没选中时提示 */
    private Reader selectedReader() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "请先在列表中选择一位读者");
            return null;
        }
        int id = (int) model.getValueAt(row, 0);
        return readerDao.getById(id);
    }

    private void onAdd() {
        ReaderDialog dialog = new ReaderDialog(getOwnerFrame(), null);
        dialog.setVisible(true);
        if (!dialog.isConfirmed()) return;
        try {
            readerDao.add(dialog.getReader());
            loadData();
            JOptionPane.showMessageDialog(this, "新增读者成功");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "新增失败：" + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onEdit() {
        Reader r = selectedReader();
        if (r == null) return;
        ReaderDialog dialog = new ReaderDialog(getOwnerFrame(), r);
        dialog.setVisible(true);
        if (!dialog.isConfirmed()) return;
        try {
            readerDao.update(dialog.getReader());
            loadData();
            JOptionPane.showMessageDialog(this, "修改成功");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "修改失败：" + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onSetMaxBorrow() {
        Reader r = selectedReader();
        if (r == null) return;
        String input = JOptionPane.showInputDialog(this,
                "请输入 " + r.getName() + "（" + r.getReaderNo() + "）的借阅上限：",
                String.valueOf(r.getMaxBorrow()));
        if (input == null) return;
        try {
            int max = Integer.parseInt(input.trim());
            if (max <= 0) throw new Exception("借阅上限必须大于 0");
            readerDao.updateMaxBorrow(r.getReaderId(), max);
            loadData();
            JOptionPane.showMessageDialog(this, "借阅上限已设置为 " + max + " 本");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "请输入合法的整数", "错误", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "设置失败：" + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onToggleStatus() {
        Reader r = selectedReader();
        if (r == null) return;
        r.setStatus(r.isFrozen() ? "normal" : "frozen");
        try {
            readerDao.update(r);
            loadData();
            JOptionPane.showMessageDialog(this, r.getName() + " 已" + (r.isFrozen() ? "冻结" : "解冻"));
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "操作失败：" + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onDelete() {
        Reader r = selectedReader();
        if (r == null) return;
        int opt = JOptionPane.showConfirmDialog(this,
                "确定删除读者 " + r.getName() + "（" + r.getReaderNo() + "）吗？",
                "确认删除", JOptionPane.OK_CANCEL_OPTION);
        if (opt != JOptionPane.OK_OPTION) return;
        try {
            readerDao.delete(r.getReaderId());
            loadData();
            JOptionPane.showMessageDialog(this, "删除成功");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "删除失败：" + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    private Frame getOwnerFrame() {
        return (Frame) SwingUtilities.getWindowAncestor(this);
    }
}
