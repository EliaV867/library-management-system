package com.library.ui;

import com.library.dao.BookDao;
import com.library.dao.CategoryDao;
import com.library.entity.Book;
import com.library.entity.Category;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.util.List;

/**
 * 图书信息管理面板（成员2）
 * 功能：图书列表（JTable）+ 多条件检索 + 新增 / 修改 / 删除
 */
public class BookManagePanel extends JPanel {

    private final BookDao bookDao = new BookDao();
    private final CategoryDao categoryDao = new CategoryDao();

    private JTextField titleField;
    private JTextField authorField;
    private JTextField isbnField;
    private JComboBox<Category> categoryBox;

    private DefaultTableModel tableModel;
    private JTable table;

    public BookManagePanel() {
        initUI();
        loadCategories();
        loadBooks();
    }

    private void initUI() {
        setLayout(new BorderLayout(10, 10));
        setBackground(UIComponentFactory.BG_COLOR);
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        // ============ 顶部：检索条件 ============
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        searchPanel.setBackground(Color.WHITE);
        searchPanel.setBorder(BorderFactory.createTitledBorder("多条件检索（可不填，任意组合）"));

        titleField = new JTextField(12);
        authorField = new JTextField(10);
        isbnField = new JTextField(12);
        categoryBox = new JComboBox<>();

        JButton searchBtn = UIComponentFactory.createPrimaryButton("查询");
        JButton resetBtn = UIComponentFactory.createButton("重置");
        searchBtn.setPreferredSize(new Dimension(80, 30));
        resetBtn.setPreferredSize(new Dimension(80, 30));

        searchPanel.add(label("书名："));
        searchPanel.add(titleField);
        searchPanel.add(label("作者："));
        searchPanel.add(authorField);
        searchPanel.add(label("ISBN："));
        searchPanel.add(isbnField);
        searchPanel.add(label("分类："));
        searchPanel.add(categoryBox);
        searchPanel.add(searchBtn);
        searchPanel.add(resetBtn);

        // ============ 中部：表格 ============
        String[] columns = {"ID", "ISBN", "书名", "作者", "出版社", "分类", "可借库存", "馆藏总数"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;  // 表格只读，改数据走弹窗
            }
        };
        table = new JTable(tableModel);
        table.setFont(UIComponentFactory.GLOBAL_FONT);
        table.getTableHeader().setFont(UIComponentFactory.GLOBAL_FONT);
        table.setRowHeight(26);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        // 点表头可以排序
        table.setRowSorter(new TableRowSorter<>(tableModel));

        JScrollPane scrollPane = new JScrollPane(table);

        // ============ 底部：操作按钮 ============
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        btnPanel.setBackground(UIComponentFactory.BG_COLOR);

        JButton addBtn = UIComponentFactory.createPrimaryButton("新增图书");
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

        add(searchPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(btnPanel, BorderLayout.SOUTH);

        // ============ 事件 ============
        searchBtn.addActionListener(e -> doSearch());
        resetBtn.addActionListener(e -> {
            titleField.setText("");
            authorField.setText("");
            isbnField.setText("");
            if (categoryBox.getItemCount() > 0) {
                categoryBox.setSelectedIndex(0);
            }
            loadBooks();
        });
        addBtn.addActionListener(e -> onAdd());
        editBtn.addActionListener(e -> onEdit());
        delBtn.addActionListener(e -> onDelete());
        refreshBtn.addActionListener(e -> {
            loadCategories();
            loadBooks();
        });
        // 输完回车直接查
        titleField.addActionListener(e -> doSearch());
        authorField.addActionListener(e -> doSearch());
        isbnField.addActionListener(e -> doSearch());
    }

    private JLabel label(String text) {
        JLabel lb = new JLabel(text);
        lb.setFont(UIComponentFactory.GLOBAL_FONT);
        return lb;
    }

    /**
     * 分类下拉框：第 0 项是「全部分类」（categoryId = 0 表示不按分类过滤）
     * 分类管理里增删改之后，调用本方法就能联动刷新
     */
    public void loadCategories() {
        categoryBox.removeAllItems();
        Category all = new Category();
        all.setCategoryId(0);
        all.setName("全部分类");
        categoryBox.addItem(all);

        List<Category> list = categoryDao.findAll();
        for (Category c : list) {
            categoryBox.addItem(c);
        }
    }

    /** 加载全部图书 */
    public void loadBooks() {
        fillTable(bookDao.findAll());
    }

    /** 按当前检索条件查 */
    private void doSearch() {
        String title = titleField.getText();
        String author = authorField.getText();
        String isbn = isbnField.getText();
        Category c = (Category) categoryBox.getSelectedItem();
        int categoryId = (c == null) ? 0 : c.getCategoryId();

        fillTable(bookDao.search(title, author, categoryId, isbn));
    }

    private void fillTable(List<Book> books) {
        tableModel.setRowCount(0);
        for (Book b : books) {
            tableModel.addRow(new Object[]{
                    b.getBookId(),
                    b.getIsbn(),
                    b.getTitle(),
                    b.getAuthor(),
                    b.getPublisher(),
                    b.getCategoryName() == null ? "未分类" : b.getCategoryName(),
                    b.getStock(),
                    b.getTotal()
            });
        }
    }

    private void onAdd() {
        if (categoryBox.getItemCount() <= 1) {
            JOptionPane.showMessageDialog(this, "还没有任何分类，请先去「分类管理」添加分类", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        BookEditDialog dialog = new BookEditDialog((Frame) SwingUtilities.getWindowAncestor(this), null);
        dialog.setVisible(true);
        if (dialog.isConfirmed()) {
            Book b = dialog.getBook();
            if (bookDao.findByIsbn(b.getIsbn()) != null) {
                JOptionPane.showMessageDialog(this, "ISBN 已存在：" + b.getIsbn(), "提示", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (bookDao.insert(b)) {
                JOptionPane.showMessageDialog(this, "新增成功");
                loadBooks();
            } else {
                JOptionPane.showMessageDialog(this, "新增失败，请检查数据", "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void onEdit() {
        Book selected = getSelectedBook();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "请先在表格里选一本书");
            return;
        }
        BookEditDialog dialog = new BookEditDialog((Frame) SwingUtilities.getWindowAncestor(this), selected);
        dialog.setVisible(true);
        if (dialog.isConfirmed()) {
            if (bookDao.update(dialog.getBook())) {
                JOptionPane.showMessageDialog(this, "修改成功");
                loadBooks();
            } else {
                JOptionPane.showMessageDialog(this, "修改失败", "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void onDelete() {
        Book selected = getSelectedBook();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "请先在表格里选一本书");
            return;
        }
        int ok = JOptionPane.showConfirmDialog(this,
                "确定删除《" + selected.getTitle() + "》吗？此操作不可撤销。",
                "确认删除", JOptionPane.OK_CANCEL_OPTION);
        if (ok == JOptionPane.OK_OPTION) {
            if (bookDao.delete(selected.getBookId())) {
                JOptionPane.showMessageDialog(this, "删除成功");
                loadBooks();
            } else {
                JOptionPane.showMessageDialog(this, "删除失败（可能这本书还有未归还的借阅记录）", "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /** 取表格里选中的那本书（用 ID 回数据库查一遍，拿到最新数据） */
    private Book getSelectedBook() {
        int row = table.getSelectedRow();
        if (row < 0) {
            return null;
        }
        int modelRow = table.convertRowIndexToModel(row);
        int id = (int) tableModel.getValueAt(modelRow, 0);
        return bookDao.findById(id);
    }
}
