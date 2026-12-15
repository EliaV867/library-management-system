package com.library.ui;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;

/**
 * 图书管理系统 - UI 界面设计与风格统一核心类
 * 说明：界面与之前美化版一致；同时提供 static 按钮/弹窗/圆角面板供全系统调用
 */
public class UIComponentFactory extends JFrame {

    // ===== 全局统一配色 =====
    public static final Color BG          = new Color(241, 245, 250);
    public static final Color BG_COLOR = BG; 
    public static final Color CARD        = Color.WHITE;
    public static final Color PRIMARY     = new Color(37, 99, 235);
    public static final Color TEXT        = new Color(15, 23, 42);
    public static final Color SUB         = new Color(100, 116, 139);
    public static final Color MUTED       = new Color(148, 163, 184);
    public static final Color LINE        = new Color(238, 242, 246);

    public static final Color GREEN_BG    = new Color(220, 252, 231);
    public static final Color GREEN_FG    = new Color(22, 101, 52);
    public static final Color RED_BG      = new Color(254, 226, 226);
    public static final Color RED_FG      = new Color(185, 28, 28);

    public static final Color C_BLUE_BG   = new Color(239, 246, 255);
    public static final Color C_PURPLE_BG = new Color(245, 243, 255);
    public static final Color C_GREEN_BG  = new Color(236, 253, 245);
    public static final Color BLUE_BG = new Color(239, 246, 255);
    // ===== 全局统一字体 =====
    public static final String FONT_NAME = "微软雅黑";
    public static final Font FONT_TITLE   = new Font(FONT_NAME, Font.BOLD, 20);
    public static final Font GLOBAL_FONT =new Font(FONT_NAME, Font.PLAIN, 13);
    public static final Font FONT_SECTION = new Font(FONT_NAME, Font.BOLD, 15);
    public static final Font FONT_BODY    = new Font(FONT_NAME, Font.PLAIN, 12);
    public static final Font FONT_SMALL   = new Font(FONT_NAME, Font.PLAIN, 10);
    public static final Font FONT_BOLD    = new Font(FONT_NAME, Font.BOLD, 12);
    public static final Font FONT_NUMBER  = new Font(FONT_NAME, Font.BOLD, 26);

    // ===== 展示数据（对应你 SQL 里的 book 测试数据） =====
    private static final String[] COLUMNS = {"书名 / 作者", "ISBN", "库存状态"};
    private static final Object[][] BOOKS_DATA = {
            {"Java编程思想\nBruce Eckel", "9787111111111", "可借阅 (库存5)"},
            {"红楼梦\n曹雪芹",            "9787020000001", "可借阅 (库存3)"}
    };

    // ==================== 全局统一样式方法（供组员和其他面板调用） ====================

    /** 统一样式主按钮 */
    public static JButton createButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BOLD);
        btn.setForeground(Color.WHITE);
        btn.setBackground(PRIMARY);
        btn.setFocusPainted(false);
        btn.setBorder(new EmptyBorder(8, 18, 8, 18));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) {
                btn.setBackground(new Color(29, 78, 216));
            }
            @Override public void mouseExited(MouseEvent e) {
                btn.setBackground(PRIMARY);
            }
        });
        return btn;
    }
    /** 兼容调用：主按钮（与 createButton 样式一致） */
    public static JButton createPrimaryButton(String text) {
        return createButton(text);
    }
    /** 统一次要按钮 */
    public static JButton createSecondaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BOLD);
        btn.setForeground(TEXT);
        btn.setBackground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorder(new CompoundBorder(
                new LineBorder(LINE, 1, true),
                new EmptyBorder(7, 16, 7, 16)));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    /** 统一信息弹窗 */
    public static void showInfo(Component parent, String msg) {
        JOptionPane.showMessageDialog(parent, msg, "提示", JOptionPane.INFORMATION_MESSAGE);
    }

    /** 统一错误弹窗 */
    public static void showError(Component parent, String msg) {
        JOptionPane.showMessageDialog(parent, msg, "错误", JOptionPane.ERROR_MESSAGE);
    }

    // ==================== 构造器 ====================
    public UIComponentFactory() {
        setTitle("图书管理系统 - 界面设计");
        setSize(1280, 800);
        setMinimumSize(new Dimension(1000, 640));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout(0, 16));
        root.setBackground(BG);
        root.setBorder(new EmptyBorder(20, 24, 20, 24));

        root.add(buildTopBar(), BorderLayout.NORTH);
        root.add(buildCenter(), BorderLayout.CENTER);
        root.add(buildFooter(), BorderLayout.SOUTH);

        setContentPane(root);
    }

    // ==================== 顶部栏 ====================
    private JPanel buildTopBar() {
        RoundedPanel bar = new RoundedPanel(20, CARD);
        bar.setLayout(new BorderLayout());
        bar.setBorder(new EmptyBorder(12, 18, 12, 18));
        bar.setPreferredSize(new Dimension(0, 72));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        left.setOpaque(false);

        RoundedPanel logo = new RoundedPanel(14, PRIMARY);
        logo.setPreferredSize(new Dimension(46, 46));
        logo.setLayout(new BorderLayout());
        JLabel logoIcon = new JLabel("📚", SwingConstants.CENTER);
        logoIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 22));
        logo.add(logoIcon);

        JPanel titles = new JPanel(new GridLayout(2, 1, 0, 0));
        titles.setOpaque(false);
        JLabel t1 = new JLabel("图书管理系统");
        t1.setFont(FONT_TITLE);
        t1.setForeground(TEXT);
        JLabel t2 = new JLabel("Library Management System");
        t2.setFont(new Font(FONT_NAME, Font.PLAIN, 11));
        t2.setForeground(MUTED);
        titles.add(t1);
        titles.add(t2);

        left.add(logo);
        left.add(titles);
        bar.add(left, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        right.setOpaque(false);

        RoundedPanel search = new RoundedPanel(20, new Color(241, 245, 249));
        search.setPreferredSize(new Dimension(240, 38));
        search.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 8));
        JLabel sIcon = new JLabel("🔍");
        sIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 13));
        JLabel sText = new JLabel("搜索图书、作者…");
        sText.setFont(FONT_BODY);
        sText.setForeground(MUTED);
        search.add(sIcon);
        search.add(sText);

        RoundedPanel user = new RoundedPanel(20, new Color(248, 250, 252));
        user.setPreferredSize(new Dimension(140, 38));
        user.setLayout(new FlowLayout(FlowLayout.LEFT, 8, 4));
        RoundedPanel avatar = new RoundedPanel(15, PRIMARY);
        avatar.setPreferredSize(new Dimension(30, 30));
        avatar.setLayout(new BorderLayout());
        JLabel avTxt = new JLabel("管", SwingConstants.CENTER);
        avTxt.setFont(new Font(FONT_NAME, Font.BOLD, 13));
        avTxt.setForeground(Color.WHITE);
        avatar.add(avTxt);
        JLabel uName = new JLabel("管理员");
        uName.setFont(FONT_BOLD);
        uName.setForeground(TEXT);
        user.add(avatar);
        user.add(uName);

        right.add(search);
        right.add(user);
        bar.add(right, BorderLayout.EAST);

        return bar;
    }

    // ==================== 中间区 ====================
    private JPanel buildCenter() {
        JPanel center = new JPanel(new BorderLayout(0, 16));
        center.setBackground(BG);

        // 3 个统计卡片（无会员模块）
        JPanel stats = new JPanel(new GridLayout(1, 3, 14, 0));
        stats.setOpaque(false);
        stats.add(statCard("总藏书量", "8", "📚", C_BLUE_BG));
        stats.add(statCard("当前可借", "8", "📖", C_GREEN_BG));
        stats.add(statCard("图书种类", "2", "📅", C_PURPLE_BG));
        center.add(stats, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridBagLayout());
        grid.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.BOTH;
        g.weighty = 1;

        g.gridx = 0; g.weightx = 2.2; g.insets = new Insets(0, 0, 0, 14);
        grid.add(buildBookPanel(), g);

        g.gridx = 1; g.weightx = 1.0; g.insets = new Insets(0, 0, 0, 0);
        grid.add(buildSidePanel(), g);

        center.add(grid, BorderLayout.CENTER);
        return center;
    }

    private JPanel statCard(String label, String value, String icon, Color iconBg) {
        RoundedPanel card = new RoundedPanel(18, CARD);
        card.setLayout(new BorderLayout());
        card.setBorder(new EmptyBorder(16, 18, 16, 18));

        JPanel txt = new JPanel(new GridLayout(2, 1, 0, 4));
        txt.setOpaque(false);
        JLabel l = new JLabel(label);
        l.setFont(FONT_BODY);
        l.setForeground(SUB);
        JLabel v = new JLabel(value);
        v.setFont(FONT_NUMBER);
        v.setForeground(TEXT);
        txt.add(l); txt.add(v);

        RoundedPanel ic = new RoundedPanel(14, iconBg);
        ic.setPreferredSize(new Dimension(48, 48));
        ic.setLayout(new BorderLayout());
        JLabel il = new JLabel(icon, SwingConstants.CENTER);
        il.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 20));
        ic.add(il);

        card.add(txt, BorderLayout.WEST);
        card.add(ic, BorderLayout.EAST);
        return card;
    }

    // ---------- 左侧图书表格 ----------
    private JPanel buildBookPanel() {
        RoundedPanel panel = new RoundedPanel(22, CARD);
        panel.setLayout(new BorderLayout(0, 10));
        panel.setBorder(new EmptyBorder(16, 16, 10, 16));

        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        JPanel hLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        hLeft.setOpaque(false);
        JLabel hi = new JLabel("📘");
        hi.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 15));
        JLabel ht = new JLabel("图书列表");
        ht.setFont(FONT_SECTION);
        ht.setForeground(TEXT);
        hLeft.add(hi); hLeft.add(ht);

        JLabel hRight = new JLabel("查看全部 →");
        hRight.setFont(new Font(FONT_NAME, Font.PLAIN, 11));
        hRight.setForeground(PRIMARY);
        hRight.setCursor(new Cursor(Cursor.HAND_CURSOR));

        head.add(hLeft, BorderLayout.WEST);
        head.add(hRight, BorderLayout.EAST);
        panel.add(head, BorderLayout.NORTH);

        DefaultTableModel model = new DefaultTableModel(BOOKS_DATA, COLUMNS) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(model);
        table.setFont(FONT_BODY);
        table.setForeground(TEXT);
        table.setBackground(CARD);
        table.setRowHeight(56);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionBackground(new Color(239, 246, 255));
        table.setSelectionForeground(TEXT);
        table.setFillsViewportHeight(true);
        table.setFocusable(false);

        JTableHeader th = table.getTableHeader();
        th.setFont(new Font(FONT_NAME, Font.BOLD, 11));
        th.setForeground(MUTED);
        th.setBackground(CARD);
        th.setBorder(new MatteBorder(0, 0, 1, 0, LINE));
        th.setPreferredSize(new Dimension(0, 34));
        th.setReorderingAllowed(false);
        th.setDefaultRenderer(new TableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object v,
                    boolean s, boolean f, int r, int c) {
                JLabel l = new JLabel(v.toString());
                l.setFont(new Font(FONT_NAME, Font.BOLD, 11));
                l.setForeground(MUTED);
                l.setBackground(CARD);
                l.setOpaque(true);
                l.setBorder(new EmptyBorder(0, 8, 0, 8));
                return l;
            }
        });

        table.getColumnModel().getColumn(0).setPreferredWidth(260);
        table.getColumnModel().getColumn(1).setPreferredWidth(150);
        table.getColumnModel().getColumn(2).setPreferredWidth(120);

        table.getColumnModel().getColumn(0).setCellRenderer(new BookRenderer());
        table.getColumnModel().getColumn(2).setCellRenderer(new BadgeRenderer());

        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getViewport().setBackground(CARD);
        sp.setBackground(CARD);

        RoundedPanel wrap = new RoundedPanel(14, CARD);
        wrap.setLayout(new BorderLayout());
        wrap.add(sp);

        panel.add(wrap, BorderLayout.CENTER);
        return panel;
    }

    // ---------- 右侧面板 ----------
    private JPanel buildSidePanel() {
        JPanel side = new JPanel(new GridLayout(2, 1, 0, 14));
        side.setOpaque(false);
        side.add(buildOverviewPanel());
        side.add(buildQuickPanel());
        return side;
    }

    private JPanel buildOverviewPanel() {
        RoundedPanel panel = new RoundedPanel(22, CARD);
        panel.setLayout(new BorderLayout(0, 10));
        panel.setBorder(new EmptyBorder(14, 14, 14, 14));

        JPanel head = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        head.setOpaque(false);
        JLabel hi = new JLabel("📊");
        hi.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 13));
        JLabel ht = new JLabel("库存概览");
        ht.setFont(new Font(FONT_NAME, Font.BOLD, 14));
        ht.setForeground(TEXT);
        head.add(hi); head.add(ht);
        panel.add(head, BorderLayout.NORTH);

        JPanel tips = new JPanel();
        tips.setOpaque(false);
        tips.setLayout(new BoxLayout(tips, BoxLayout.Y_AXIS));
        tips.add(tipRow("📌", "图书总数", "库存总量 8 本"));
        tips.add(Box.createVerticalStrut(12));
        tips.add(tipRow("🟢", "状态说明", "stock > 0 显示「可借阅」"));
        tips.add(Box.createVerticalStrut(12));
        tips.add(tipRow("🔴", "状态说明", "stock = 0 显示「已借出」"));
        tips.add(Box.createVerticalStrut(12));
        tips.add(tipRow("🔎", "快捷操作", "支持按书名/作者筛选"));

        panel.add(tips, BorderLayout.CENTER);
        return panel;
    }

    private JPanel tipRow(String icon, String title, String desc) {
        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setOpaque(false);

        RoundedPanel ic = new RoundedPanel(10, new Color(248, 250, 252));
        ic.setPreferredSize(new Dimension(32, 32));
        ic.setLayout(new BorderLayout());
        JLabel il = new JLabel(icon, SwingConstants.CENTER);
        il.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 13));
        ic.add(il);

        JPanel txt = new JPanel(new GridLayout(2, 1, 0, 1));
        txt.setOpaque(false);
        JLabel tl = new JLabel(title);
        tl.setFont(new Font(FONT_NAME, Font.BOLD, 11));
        tl.setForeground(TEXT);
        JLabel dl = new JLabel(desc);
        dl.setFont(FONT_SMALL);
        dl.setForeground(SUB);
        txt.add(tl); txt.add(dl);

        row.add(ic, BorderLayout.WEST);
        row.add(txt, BorderLayout.CENTER);
        return row;
    }

    private JPanel buildQuickPanel() {
        RoundedPanel panel = new RoundedPanel(22, CARD);
        panel.setLayout(new BorderLayout(0, 8));
        panel.setBorder(new EmptyBorder(14, 14, 14, 14));

        JPanel head = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        head.setOpaque(false);
        JLabel hi = new JLabel("⚡");
        hi.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 13));
        JLabel ht = new JLabel("快捷入口");
        ht.setFont(new Font(FONT_NAME, Font.BOLD, 14));
        ht.setForeground(TEXT);
        head.add(hi); head.add(ht);
        panel.add(head, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(1, 3, 10, 10));
        grid.setOpaque(false);
        grid.add(quickItem("➕", "新增图书"));
        grid.add(quickItem("🤝", "借书登记"));
        grid.add(quickItem("↩️", "归还处理"));
        panel.add(grid, BorderLayout.CENTER);
        return panel;
    }

    private JPanel quickItem(String icon, String text) {
        final RoundedPanel item = new RoundedPanel(12, new Color(248, 250, 252));
        item.setLayout(new BoxLayout(item, BoxLayout.Y_AXIS));
        item.setBorder(new EmptyBorder(8, 6, 8, 6));
        item.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JLabel ic = new JLabel(icon, SwingConstants.CENTER);
        ic.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 18));
        ic.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel tx = new JLabel(text, SwingConstants.CENTER);
        tx.setFont(FONT_SMALL);
        tx.setForeground(SUB);
        tx.setAlignmentX(Component.CENTER_ALIGNMENT);

        item.add(Box.createVerticalGlue());
        item.add(ic);
        item.add(Box.createVerticalStrut(4));
        item.add(tx);
        item.add(Box.createVerticalGlue());

        item.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) {
                item.bg = new Color(239, 246, 255);
                item.repaint();
            }
            @Override public void mouseExited(MouseEvent e) {
                item.bg = new Color(248, 250, 252);
                item.repaint();
            }
        });
        return item;
    }

    // ==================== 底部 ====================
    private JPanel buildFooter() {
        RoundedPanel f = new RoundedPanel(16, CARD);
        f.setLayout(new BorderLayout());
        f.setBorder(new EmptyBorder(10, 18, 10, 18));
        f.setPreferredSize(new Dimension(0, 42));

        JPanel l = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 0));
        l.setOpaque(false);
        JLabel s1 = new JLabel("● 界面运行正常");
        s1.setFont(FONT_SMALL);
        s1.setForeground(new Color(34, 197, 94));
        JLabel s2 = new JLabel("💾 UIComponentFactory 模块");
        s2.setFont(FONT_SMALL);
        s2.setForeground(MUTED);
        l.add(s1); l.add(s2);

        JLabel r = new JLabel("v2.4.0 · UI Design");
        r.setFont(FONT_SMALL);
        r.setForeground(MUTED);

        f.add(l, BorderLayout.WEST);
        f.add(r, BorderLayout.EAST);
        return f;
    }

    // ==================== 圆角面板 & 渲染器 ====================
    public static class RoundedPanel extends JPanel {
        public int radius;
        public Color bg;
        public RoundedPanel(int radius, Color bg) {
            this.radius = radius;
            this.bg = bg;
            setOpaque(false);
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(bg);
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), radius, radius));
            g2.dispose();
            super.paintComponent(g);
        }
    }

    static class BookRenderer extends DefaultTableCellRenderer {
        @Override public Component getTableCellRendererComponent(JTable t, Object v,
                boolean sel, boolean focus, int row, int col) {
            String s = v == null ? "" : v.toString();
            String[] p = s.split("\n");
            String title = p.length > 0 ? p[0] : "";
            String author = p.length > 1 ? p[1] : "";

            JPanel panel = new JPanel(new BorderLayout(10, 0));
            panel.setBackground(sel ? new Color(239, 246, 255) : CARD);
            panel.setBorder(new EmptyBorder(6, 6, 6, 6));

            RoundedPanel thumb = new RoundedPanel(10, new Color(241, 245, 249));
            thumb.setPreferredSize(new Dimension(38, 38));
            thumb.setLayout(new BorderLayout());
            JLabel ic = new JLabel("📖", SwingConstants.CENTER);
            ic.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 15));
            thumb.add(ic);

            JPanel txt = new JPanel(new GridLayout(2, 1, 0, 2));
            txt.setOpaque(false);
            JLabel tl = new JLabel(title);
            tl.setFont(FONT_BOLD);
            tl.setForeground(TEXT);
            JLabel al = new JLabel(author);
            al.setFont(FONT_SMALL);
            al.setForeground(MUTED);
            txt.add(tl); txt.add(al);

            panel.add(thumb, BorderLayout.WEST);
            panel.add(txt, BorderLayout.CENTER);
            return panel;
        }
    }

    static class BadgeRenderer extends DefaultTableCellRenderer {
        @Override public Component getTableCellRendererComponent(JTable t, Object v,
                boolean sel, boolean focus, int row, int col) {
            String s = v == null ? "" : v.toString();
            boolean available = s.contains("可借阅") || (!s.contains("已借出") && !s.contains("无库存"));
            Color bg = available ? GREEN_BG : RED_BG;
            Color fg = available ? GREEN_FG : RED_FG;

            JPanel panel = new JPanel(new GridBagLayout());
            panel.setBackground(sel ? new Color(239, 246, 255) : CARD);

            RoundedPanel badge = new RoundedPanel(12, bg);
            badge.setPreferredSize(new Dimension(90, 26));
            badge.setLayout(new BorderLayout());
            JLabel l = new JLabel(s, SwingConstants.CENTER);
            l.setFont(new Font(FONT_NAME, Font.BOLD, 10));
            l.setForeground(fg);
            badge.add(l);

            panel.add(badge);
            return panel;
        }
    }

    // ==================== 入口 ====================
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        UIManager.put("Label.font", new Font(FONT_NAME, Font.PLAIN, 12));
        UIManager.put("Table.font", new Font(FONT_NAME, Font.PLAIN, 12));
        UIManager.put("TableHeader.font", new Font(FONT_NAME, Font.BOLD, 11));

        SwingUtilities.invokeLater(() -> new UIComponentFactory().setVisible(true));
    }
}