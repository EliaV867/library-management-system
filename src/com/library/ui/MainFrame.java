package com.library.ui;

import com.library.dao.ReaderDao;
import com.library.entity.Reader;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {
    private final String role;
    private final String username;

    private final JPanel centerPanel;
    private final CardLayout cardLayout;

    private ReaderManagePanel readerManagePanel;
    private BorrowManagePanel borrowManagePanel;
    private MyBorrowPanel myBorrowPanel;
    private ReturnPanel returnPanel;
    private FinePanel finePanel;

    public MainFrame(String role, String username) {
        this.role = role;
        this.username = username;

        setTitle("图书管理系统 (" + ("admin".equals(role) ? "管理员" : "读者") + ") - " + username);
        setSize(1000, 640);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        centerPanel = new JPanel(cardLayout);

        // 基础卡片
        centerPanel.add(createWelcomePanel(), "welcome");

        // 成员2：图书信息管理 + 分类管理
        BookManagePanel bookManagePanel = new BookManagePanel();
        CategoryManagePanel categoryManagePanel = new CategoryManagePanel(bookManagePanel::loadCategories);
        centerPanel.add(bookManagePanel, "book_manage");
        centerPanel.add(categoryManagePanel, "category_manage");

        centerPanel.add(createPlaceholderPanel("【借阅管理界面 - 占位】"), "borrow_manage");

        // 读者端：图书查询（接入成员3/4的 ReaderSelfPanel）
        centerPanel.add(new ReaderSelfPanel(), "search");

        // 成员5：统计报表卡片
        centerPanel.add(new OverduePanel(), "overdue");
        centerPanel.add(new Top10Panel(), "top10");

        add(centerPanel, BorderLayout.CENTER);

        JMenuBar menuBar = new JMenuBar();

        JMenu systemMenu = new JMenu("系统");
        JMenuItem changePwdItem = new JMenuItem("修改密码");
        JMenuItem logoutItem = new JMenuItem("注销登录");
        systemMenu.add(changePwdItem);
        systemMenu.add(logoutItem);
        menuBar.add(systemMenu);

        if ("admin".equals(role)) {
            // ================= 图书管理 =================
            JMenu bookMenu = new JMenu("图书管理");
            JMenuItem bookItem = new JMenuItem("图书列表");
            bookItem.addActionListener(e -> cardLayout.show(centerPanel, "book_manage"));
            bookMenu.add(bookItem);

            JMenuItem categoryItem = new JMenuItem("分类管理");
            categoryItem.addActionListener(e -> cardLayout.show(centerPanel, "category_manage"));
            bookMenu.add(categoryItem);

            menuBar.add(bookMenu);

            // ================= 读者管理 =================
            JMenu readerMenu = new JMenu("读者管理");
            JMenuItem readerItem = new JMenuItem("读者信息管理");
            readerItem.addActionListener(e -> {
                if (readerManagePanel == null) {
                    readerManagePanel = new ReaderManagePanel();
                    centerPanel.add(readerManagePanel, "reader_manage");
                }
                cardLayout.show(centerPanel, "reader_manage");
            });
            readerMenu.add(readerItem);
            menuBar.add(readerMenu);

            // ================= 借阅管理 =================
            JMenu borrowMenu = new JMenu("借阅管理");
            JMenuItem borrowItem = new JMenuItem("借阅登记 / 查询");
            borrowItem.addActionListener(e -> {
                if (borrowManagePanel == null) {
                    borrowManagePanel = new BorrowManagePanel();
                    centerPanel.add(borrowManagePanel, "borrow_manage");
                }
                borrowManagePanel.loadRecords();
                cardLayout.show(centerPanel, "borrow_manage");
            });
            borrowMenu.add(borrowItem);

            // 新增：图书归还
            JMenuItem returnItem = new JMenuItem("图书归还");
            returnItem.addActionListener(e -> {
                if (returnPanel == null) {
                    returnPanel = new ReturnPanel();
                    centerPanel.add(returnPanel, "return");
                }
                cardLayout.show(centerPanel, "return");
            });
            borrowMenu.add(returnItem);

            menuBar.add(borrowMenu);

            // ================= 罚款管理 =================
            JMenu fineMenu = new JMenu("罚款管理");
            JMenuItem fineItem = new JMenuItem("罚款记录与缴纳");
            fineItem.addActionListener(e -> {
                if (finePanel == null) {
                    finePanel = new FinePanel();
                    centerPanel.add(finePanel, "fine");
                }
                cardLayout.show(centerPanel, "fine");
            });
            fineMenu.add(fineItem);
            menuBar.add(fineMenu);

            // ================= 统计报表 =================
            JMenu reportMenu = new JMenu("统计报表");
            JMenuItem overdueItem = new JMenuItem("逾期未还名单");
            overdueItem.addActionListener(e -> cardLayout.show(centerPanel, "overdue"));
            reportMenu.add(overdueItem);

            JMenuItem top10Item = new JMenuItem("借阅排行榜");
            top10Item.addActionListener(e -> cardLayout.show(centerPanel, "top10"));
            reportMenu.add(top10Item);

            menuBar.add(reportMenu);

        } else {
            // ================= 读者端 =================
            JMenu searchMenu = new JMenu("图书查询");
            JMenuItem searchItem = new JMenuItem("去查询");
            searchItem.addActionListener(e -> cardLayout.show(centerPanel, "search"));
            searchMenu.add(searchItem);
            menuBar.add(searchMenu);

            JMenu myMenu = new JMenu("我的借阅");
            JMenuItem myItem = new JMenuItem("查看 / 续借");
            myItem.addActionListener(e -> {
                if (myBorrowPanel == null) {
                    Reader self = new ReaderDao().getByReaderNo(username);
                    String readerNo = self != null ? self.getReaderNo() : username;
                    myBorrowPanel = new MyBorrowPanel(readerNo);
                    centerPanel.add(myBorrowPanel, "my_borrow");
                }
                myBorrowPanel.loadRecords();
                cardLayout.show(centerPanel, "my_borrow");
            });
            myMenu.add(myItem);
            menuBar.add(myMenu);
        }

        setJMenuBar(menuBar);

        changePwdItem.addActionListener(e -> new PasswordFrame(this.username).setVisible(true));
        logoutItem.addActionListener(e -> {
            this.dispose();
            new LoginFrame().setVisible(true);
        });
    }

    private JPanel createWelcomePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        JLabel label = new JLabel("欢迎使用图书管理系统，请点击上方菜单开始操作。", JLabel.CENTER);
        label.setFont(new Font("微软雅黑", Font.BOLD, 24));
        panel.add(label, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createPlaceholderPanel(String text) {
        JPanel panel = new JPanel();
        panel.setBackground(new Color(240, 248, 255));
        panel.add(new JLabel(text));
        return panel;
    }
}