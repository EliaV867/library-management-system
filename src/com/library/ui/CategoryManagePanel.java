package com.library.ui;

import com.library.dao.CategoryDao;
import com.library.entity.Category;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * 分类管理面板（成员2）
 * 功能：分类的增、删、改、查（JTable 显示，每行带该分类下的图书数量）
 */
public class CategoryManagePanel extends JPanel {

    private final CategoryDao categoryDao = new CategoryDao();

    private DefaultTableModel tableModel;
    private JTable table;

    /** 分类变动后通知别的面板（图书管理里的分类下拉框要跟着刷新） */
    private final Runnable onChanged;

    public CategoryManagePanel(Runnable onChanged) {
        this.onChanged = onChanged;
        initUI();
        loadData();
    }

    private void initUI() {
        setLayout(new BorderLayout(10, 10));
        setBackground(UIComponentFactory.BG_COLOR);
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JLabel tip = new JLabel("提示：删除分类不会删掉图书，那些书的分类会变成「未分类」。");
        tip.setFont(UIComponentFactory.GLOBAL_FONT);
        tip.setForeground(new Color(120, 120, 120));

        String[] columns = {"ID", "分类名称", "分类说明", "图书数量"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setFont(UIComponentFactory.GLOBAL_FONT);
        table.getTableHeader().setFont(UIComponentFactory.GLOBAL_FONT);
        table.setRowHeight(26);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scrollPane = new JScrollPane(table);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        btnPanel.setBackground(UIComponentFactory.BG_COLOR);

        JButton addBtn = UIComponentFactory.createPrimaryButton("新增分类");
        JButton editBtn = UIComponentFactory.createButton("修改");
        JButton delBtn = UIComponentFactory.createButton("删除");
        JButton refreshBtn = UIComponentFactory.createButton("刷新");

        addBtn.setPreferredSize(new Dimension(110, 32));
        editBtn.setPreferredSize(new Dimension(90, 32));
        delBtn.setPreferredSize(new Dimension(90, 32));
        refreshBtn.setPreferredSize(new Dimension(90, 32));

        btnPanel.add(addBtn);
        btnPanel.add(editBtn);
        btnPanel.add(delBtn);
        btnPanel.add(refreshBtn);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        top.setBackground(UIComponentFactory.BG_COLOR);
        top.add(tip);

        add(top, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(btnPanel, BorderLayout.SOUTH);

        addBtn.addActionListener(e -> onAdd());
        editBtn.addActionListener(e -> onEdit());
        delBtn.addActionListener(e -> onDelete());
        refreshBtn.addActionListener(e -> loadData());
    }

    /** 重新从数据库加载分类列表 */
    public void loadData() {
        tableModel.setRowCount(0);
        List<Category> list = categoryDao.findAll();
        for (Category c : list) {
            tableModel.addRow(new Object[]{
                    c.getCategoryId(),
                    c.getName(),
                    c.getDescription() == null ? "" : c.getDescription(),
                    categoryDao.countBooks(c.getCategoryId())
            });
        }
    }

    private void onAdd() {
        Category c = showDialog(null);
        if (c == null) {
            return;
        }
        if (categoryDao.findByName(c.getName()) != null) {
            JOptionPane.showMessageDialog(this, "分类「" + c.getName() + "」已存在", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (categoryDao.insert(c)) {
            loadData();
            notifyChanged();
        } else {
            JOptionPane.showMessageDialog(this, "新增失败", "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onEdit() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "请先在表格里选一个分类");
            return;
        }
        int id = (int) tableModel.getValueAt(row, 0);
        Category old = categoryDao.findById(id);
        if (old == null) {
            JOptionPane.showMessageDialog(this, "这个分类已经不存在了，请刷新");
            return;
        }
        Category c = showDialog(old);
        if (c == null) {
            return;
        }
        Category sameName = categoryDao.findByName(c.getName());
        if (sameName != null && sameName.getCategoryId() != c.getCategoryId()) {
            JOptionPane.showMessageDialog(this, "分类名「" + c.getName() + "」已被占用", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (categoryDao.update(c)) {
            loadData();
            notifyChanged();
        } else {
            JOptionPane.showMessageDialog(this, "修改失败", "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onDelete() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "请先在表格里选一个分类");
            return;
        }
        int id = (int) tableModel.getValueAt(row, 0);
        String name = (String) tableModel.getValueAt(row, 1);
        int bookCount = categoryDao.countBooks(id);

        String msg = "确定删除分类「" + name + "」吗？";
        if (bookCount > 0) {
            msg += "\n该分类下还有 " + bookCount + " 本书，删除后这些书的分类会变成「未分类」（书不会被删）。";
        }
        int ok = JOptionPane.showConfirmDialog(this, msg, "确认删除", JOptionPane.OK_CANCEL_OPTION);
        if (ok == JOptionPane.OK_OPTION) {
            if (categoryDao.delete(id)) {
                loadData();
                notifyChanged();
            } else {
                JOptionPane.showMessageDialog(this, "删除失败", "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * 新增/修改共用的小弹窗
     * @param old 传 null 表示新增
     * @return 填好的 Category，取消则返回 null
     */
    private Category showDialog(Category old) {
        JTextField nameField = new JTextField(old == null ? "" : old.getName(), 15);
        JTextField descField = new JTextField(old == null ? "" : (old.getDescription() == null ? "" : old.getDescription()), 15);
        nameField.setFont(UIComponentFactory.GLOBAL_FONT);
        descField.setFont(UIComponentFactory.GLOBAL_FONT);

        JPanel panel = new JPanel(new GridLayout(2, 2, 8, 8));
        panel.add(new JLabel("分类名称："));
        panel.add(nameField);
        panel.add(new JLabel("分类说明："));
        panel.add(descField);

        int ok = JOptionPane.showConfirmDialog(this, panel,
                old == null ? "新增分类" : "修改分类",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (ok != JOptionPane.OK_OPTION) {
            return null;
        }

        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "分类名称不能为空", "提示", JOptionPane.WARNING_MESSAGE);
            return null;
        }

        Category c = (old == null) ? new Category() : old;
        c.setName(name);
        c.setDescription(descField.getText().trim());
        return c;
    }

    private void notifyChanged() {
        if (onChanged != null) {
            onChanged.run();
        }
    }
}
