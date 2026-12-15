package com.library.ui;

import com.library.entity.Reader;

import javax.swing.*;
import java.awt.*;

/**
 * 读者新增 / 修改对话框（成员3）
 */
public class ReaderDialog extends JDialog {

    private boolean confirmed = false;
    private final Reader reader;

    private final JTextField noField = new JTextField(15);
    private final JTextField nameField = new JTextField(15);
    private final JComboBox<String> genderBox = new JComboBox<>(new String[]{"男", "女"});
    private final JTextField phoneField = new JTextField(15);
    private final JSpinner maxBorrowSpinner = new JSpinner(new SpinnerNumberModel(5, 1, 20, 1));
    private final JComboBox<String> statusBox = new JComboBox<>(new String[]{"normal", "frozen"});

    public ReaderDialog(Frame owner, Reader reader) {
        super(owner, reader == null ? "新增读者" : "修改读者", true);
        this.reader = reader;

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(6, 6, 6, 6);
        gc.anchor = GridBagConstraints.WEST;

        addRow(form, gc, 0, "读者编号：", noField);
        addRow(form, gc, 1, "姓　　名：", nameField);
        addRow(form, gc, 2, "性　　别：", genderBox);
        addRow(form, gc, 3, "电　　话：", phoneField);
        addRow(form, gc, 4, "借阅上限：", maxBorrowSpinner);
        addRow(form, gc, 5, "状　　态：", statusBox);

        if (reader != null) {
            noField.setText(reader.getReaderNo());
            nameField.setText(reader.getName());
            if (reader.getGender() != null) genderBox.setSelectedItem(reader.getGender());
            phoneField.setText(reader.getPhone());
            maxBorrowSpinner.setValue(reader.getMaxBorrow());
            statusBox.setSelectedItem(reader.getStatus());
        }

        JButton okBtn = new JButton("确定");
        JButton cancelBtn = new JButton("取消");
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnPanel.add(okBtn);
        btnPanel.add(cancelBtn);

        okBtn.addActionListener(e -> onOk());
        cancelBtn.addActionListener(e -> dispose());

        setLayout(new BorderLayout());
        add(form, BorderLayout.CENTER);
        add(btnPanel, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(owner);
    }

    private void addRow(JPanel panel, GridBagConstraints gc, int row, String label, JComponent field) {
        gc.gridx = 0; gc.gridy = row;
        panel.add(new JLabel(label), gc);
        gc.gridx = 1;
        panel.add(field, gc);
    }

    private void onOk() {
        String no = noField.getText().trim();
        String name = nameField.getText().trim();
        if (no.isEmpty() || name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "读者编号和姓名不能为空");
            return;
        }
        Object value = maxBorrowSpinner.getValue();
        int maxBorrow = ((Number) value).intValue();
        if (maxBorrow <= 0) {
            JOptionPane.showMessageDialog(this, "借阅上限必须大于 0");
            return;
        }
        confirmed = true;
        dispose();
    }

    public boolean isConfirmed() { return confirmed; }

    /** 把对话框里填写的内容写回 Reader 对象 */
    public Reader getReader() {
        Reader r = reader != null ? reader : new Reader();
        r.setReaderNo(noField.getText().trim());
        r.setName(nameField.getText().trim());
        r.setGender((String) genderBox.getSelectedItem());
        r.setPhone(phoneField.getText().trim());
        r.setMaxBorrow(((Number) maxBorrowSpinner.getValue()).intValue());
        r.setStatus((String) statusBox.getSelectedItem());
        return r;
    }
}
