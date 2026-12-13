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

    public MainFrame(String role, String username) {
        this.role = role;
        this.username = username;

        setTitle("图书管理系统 (" + ("admin".equals(role) ? "管理员" : "读者") + ") - " + username);
        setSize(1000, 640);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        centerPanel = new JPanel(cardLayout);

        // 欢迎页
        centerPanel.add(createColorPanel("欢迎使用系统！请从上方菜单进入功能", Color.WHITE), "welcome");

        // 其他成员负责的模块，先用占位面板
        centerPanel.add(createColorPanel("【此处将显示图书管理界面】", Color.LIGHT_GRAY), "book_manage");
        centerPanel.add(createColorPanel("【此处将显示统计报表界面】", Color.LIGHT_GRAY), "report");
        centerPanel.add(createColorPanel("【此处将显示图书查询与预约界面】", Color.LIGHT_GRAY), "search");

        add(centerPanel, BorderLayout.CENTER);

        // 菜单栏
        JMenuBar menuBar = new JMenuBar();

        JMenu systemMenu = new JMenu("系统");
        JMenuItem changePwdItem = new JMenuItem("修改密码");
        JMenuItem logoutItem = new JMenuItem("注销登录");
        systemMenu.add(changePwdItem);
        systemMenu.add(logoutItem);
        menuBar.add(systemMenu);

        if ("admin".equals(role)) {
            JMenu bookMenu = new JMenu("图书管理");
            JMenuItem bookItem = new JMenuItem("图书列表");
            bookItem.addActionListener(e -> cardLayout.show(centerPanel, "book_manage"));
            bookMenu.add(bookItem);
            menuBar.add(bookMenu);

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
            menuBar.add(borrowMenu);

            JMenu reportMenu = new JMenu("统计报表");
            JMenuItem reportItem = new JMenuItem("借阅统计");
            reportItem.addActionListener(e -> cardLayout.show(centerPanel, "report"));
            reportMenu.add(reportItem);
            menuBar.add(reportMenu);
        } else {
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

    private JPanel createColorPanel(String text, Color bgColor) {
        JPanel panel = new JPanel();
        panel.setBackground(bgColor);
        panel.add(new JLabel(text));
        return panel;
    }
}
