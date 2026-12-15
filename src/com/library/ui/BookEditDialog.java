package com.library.ui;

import com.library.dao.CategoryDao;
import com.library.entity.Book;
import com.library.entity.Category;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * 图书新增 / 修改弹窗（成员2）
 * 传 null 进来表示新增，传 Book 进来表示修改
 */
public class BookEditDialog extends JDialog {
    private JTextField isbnField;
    private JTextField titleField;
    private JTextField authorField;
    private JTextField publisherField;
    private JTextField stockField;
    private JTextField totalField;
    private JComboBox<Category> categoryBox;

    private boolean confirmed = false;
    private Book book;   // null 表示新增，非 null 表示修改

    public BookEditDialog(Frame owner, Book book) {
        super(owner, book == null ? "新增图书" : "修改图书", true);
        this.book = book;
        initUI();
        if (book != null) {
            fillData(book);
        }
        pack();
        setLocationRelativeTo(owner);
    }

    private void initUI() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(15, 20, 10, 20));
        form.setBackground(Color.WHITE);

        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(6, 6, 6, 6);
        gc.anchor = GridBagConstraints.WEST;

        isbnField = new JTextField(18);
        titleField = new JTextField(18);
        authorField = new JTextField(18);
        publisherField = new JTextField(18);
        stockField = new JTextField(18);
        totalField = new JTextField(18);
        categoryBox = new JComboBox<>();
        categoryBox.setFont(UIComponentFactory.GLOBAL_FONT);

        addRow(form, gc, 0, "ISBN：", isbnField);
        addRow(form, gc, 1, "书名：", titleField);
        addRow(form, gc, 2, "作者：", authorField);
        addRow(form, gc, 3, "出版社：", publisherField);
        addRow(form, gc, 4, "分类：", categoryBox);
        addRow(form, gc, 5, "可借库存：", stockField);
        addRow(form, gc, 6, "馆藏总数：", totalField);

        loadCategories();

        JButton okBtn = UIComponentFactory.createPrimaryButton("保存");
        JButton cancelBtn = UIComponentFactory.createButton("取消");
        okBtn.setPreferredSize(new Dimension(90, 32));
        cancelBtn.setPreferredSize(new Dimension(90, 32));

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        btnPanel.setBackground(Color.WHITE);
        btnPanel.add(cancelBtn);
        btnPanel.add(okBtn);

        add(form, BorderLayout.CENTER);
        add(btnPanel, BorderLayout.SOUTH);

        okBtn.addActionListener(e -> onSave());
        cancelBtn.addActionListener(e -> dispose());
    }

    private void addRow(JPanel form, GridBagConstraints gc, int row, String label, JComponent field) {
        gc.gridx = 0;
        gc.gridy = row;
        JLabel lb = new JLabel(label);
        lb.setFont(UIComponentFactory.GLOBAL_FONT);
        form.add(lb, gc);

        gc.gridx = 1;
        gc.gridy = row;
        field.setFont(UIComponentFactory.GLOBAL_FONT);
        form.add(field, gc);
    }

    /** 分类下拉框数据：直接放 Category 对象，显示的是 toString() 的分类名 */
    private void loadCategories() {
        categoryBox.removeAllItems();
        List<Category> list = new CategoryDao().findAll();
        for (Category c : list) {
            categoryBox.addItem(c);
        }
        if (categoryBox.getItemCount() == 0) {
            JOptionPane.showMessageDialog(this, "还没有任何分类，请先去「分类管理」添加", "提示", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void fillData(Book b) {
        isbnField.setText(b.getIsbn());
        titleField.setText(b.getTitle());
        authorField.setText(b.getAuthor());
        publisherField.setText(b.getPublisher());
        stockField.setText(String.valueOf(b.getStock()));
        totalField.setText(String.valueOf(b.getTotal()));
        for (int i = 0; i < categoryBox.getItemCount(); i++) {
            if (categoryBox.getItemAt(i).getCategoryId() == b.getCategoryId()) {
                categoryBox.setSelectedIndex(i);
                break;
            }
        }
    }

    private void onSave() {
        String isbn = isbnField.getText().trim();
        String title = titleField.getText().trim();
        if (isbn.isEmpty() || title.isEmpty()) {
            JOptionPane.showMessageDialog(this, "ISBN 和书名不能为空", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int stock;
        int total;
        try {
            stock = Integer.parseInt(stockField.getText().trim());
            total = Integer.parseInt(totalField.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "库存和总数必须是数字", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (stock < 0 || total < 0 || stock > total) {
            JOptionPane.showMessageDialog(this, "库存不能为负，且不能大于馆藏总数", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Category c = (Category) categoryBox.getSelectedItem();
        if (c == null) {
            JOptionPane.showMessageDialog(this, "请先选择分类", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (book == null) {
            book = new Book();
        }
        book.setIsbn(isbn);
        book.setTitle(title);
        book.setAuthor(authorField.getText().trim());
        book.setPublisher(publisherField.getText().trim());
        book.setCategoryId(c.getCategoryId());
        book.setStock(stock);
        book.setTotal(total);

        confirmed = true;
        dispose();
    }

    public boolean isConfirmed() {
        return confirmed;
    }

    /** 保存时拿回填好数据的 Book */
    public Book getBook() {
        return book;
    }
}
