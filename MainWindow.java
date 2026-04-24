package com.sgms.ui;

import com.sgms.utils.Theme;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;

/**
 * Main JFrame — sidebar navigation + content area.
 */
public class MainWindow extends JFrame {

    private JPanel contentArea;
    private JLabel statusLabel;
    private JButton activeBtn = null;

    public MainWindow() {
        super("Student Grade Management System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1100, 680));
        setSize(1280, 760);
        setLocationRelativeTo(null);

        // Background panel
        JPanel root = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.BG_DARK);
                g2.fillRect(0, 0, getWidth(), getHeight());
                // Subtle radial glow top-left
                RadialGradientPaint rg = new RadialGradientPaint(
                    new Point(0, 0), 600,
                    new float[]{0f, 1f},
                    new Color[]{new Color(30, 60, 120, 60), new Color(0,0,0,0)}
                );
                g2.setPaint(rg); g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        root.setOpaque(true);
        setContentPane(root);

        root.add(buildSidebar(), BorderLayout.WEST);
        root.add(buildContentPane(), BorderLayout.CENTER);
        root.add(buildStatusBar(), BorderLayout.SOUTH);

        // Show dashboard by default
        showPanel(new DashboardPanel());
    }

    // ── Sidebar ───────────────────────────────────────────────
    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(Theme.BG_SIDEBAR);
                g2.fillRect(0, 0, getWidth(), getHeight());
                // Right border
                g2.setColor(Theme.BORDER);
                g2.fillRect(getWidth()-1, 0, 1, getHeight());
                g2.dispose();
            }
        };
        sidebar.setOpaque(false);
        sidebar.setPreferredSize(new Dimension(Theme.SIDEBAR_W, 0));
        sidebar.setLayout(new BorderLayout());

        // Logo area
        JPanel logo = new JPanel(new BorderLayout());
        logo.setOpaque(false);
        logo.setBorder(BorderFactory.createEmptyBorder(22, 18, 22, 18));
        JLabel icon = new JLabel("🎓");
        icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 32));
        JPanel logoText = new JPanel(new GridLayout(2,1));
        logoText.setOpaque(false);
        JLabel appName = new JLabel("Grade Manager");
        appName.setFont(new Font("Segoe UI", Font.BOLD, 14));
        appName.setForeground(Theme.TEXT_PRIMARY);
        JLabel version = new JLabel("v1.0  •  Minor Project");
        version.setFont(Theme.FONT_SMALL);
        version.setForeground(Theme.TEXT_MUTED);
        logoText.add(appName); logoText.add(version);
        logo.add(icon, BorderLayout.WEST);
        logo.add(logoText, BorderLayout.CENTER);

        // Nav items: label, emoji, panel supplier
        Object[][] navItems = {
            {"Dashboard",      "📊", (java.util.function.Supplier<JPanel>) DashboardPanel::new},
            {"Students",       "🎓", (java.util.function.Supplier<JPanel>) StudentPanel::new},
            {"Grades",         "📝", (java.util.function.Supplier<JPanel>) GradePanel::new},
            {"Attendance",     "📅", (java.util.function.Supplier<JPanel>) AttendancePanel::new},
            {"Subjects & Dept","📚", (java.util.function.Supplier<JPanel>) SubjectDeptPanel::new},
            {"Reports",        "📈", (java.util.function.Supplier<JPanel>) ReportPanel::new},
        };

        JPanel nav = new JPanel();
        nav.setOpaque(false);
        nav.setLayout(new BoxLayout(nav, BoxLayout.Y_AXIS));
        nav.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));

        for (Object[] item : navItems) {
            JButton btn = navButton((String)item[0], (String)item[1]);
            @SuppressWarnings("unchecked")
            java.util.function.Supplier<JPanel> supplier = (java.util.function.Supplier<JPanel>) item[2];
            btn.addActionListener(e -> {
                setActiveBtn(btn);
                showPanel(supplier.get());
                statusLabel.setText("  Section: " + item[0]);
            });
            nav.add(btn);
            nav.add(Box.createVerticalStrut(4));

            // Set dashboard as default active
            if ("Dashboard".equals(item[0])) setActiveBtn(btn);
        }

        sidebar.add(logo, BorderLayout.NORTH);
        sidebar.add(nav, BorderLayout.CENTER);

        // Bottom info
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.setBorder(BorderFactory.createEmptyBorder(12,18,16,18));
        JLabel info = new JLabel("<html><font color='#6e7ea8'>MySQL + Java Swing<br>Minor Project 2024-25</font></html>");
        info.setFont(Theme.FONT_SMALL);
        bottom.add(info, BorderLayout.CENTER);
        sidebar.add(bottom, BorderLayout.SOUTH);

        return sidebar;
    }

    private JButton navButton(String label, String emoji) {
        JButton btn = new JButton(emoji + "  " + label) {
            boolean hovered = false;
            { addMouseListener(new MouseAdapter(){
                public void mouseEntered(MouseEvent e){hovered=true;repaint();}
                public void mouseExited(MouseEvent e){hovered=false;repaint();}
            });}
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                boolean active = (this == activeBtn);
                if (active) {
                    g2.setColor(new Color(Theme.ACCENT.getRed(),Theme.ACCENT.getGreen(),Theme.ACCENT.getBlue(),35));
                    g2.fill(new RoundRectangle2D.Float(0,0,getWidth(),getHeight(),8,8));
                    g2.setColor(Theme.ACCENT);
                    g2.fillRoundRect(0,8,4,getHeight()-16,3,3);
                } else if (hovered) {
                    g2.setColor(new Color(255,255,255,12));
                    g2.fill(new RoundRectangle2D.Float(0,0,getWidth(),getHeight(),8,8));
                }
                super.paintComponent(g2);
                g2.dispose();
            }
        };
        btn.setFont(Theme.FONT_BODY);
        btn.setForeground(Theme.TEXT_PRIMARY);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btn.setPreferredSize(new Dimension(Theme.SIDEBAR_W - 20, 40));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(0,12,0,0));
        return btn;
    }

    private void setActiveBtn(JButton btn) {
        activeBtn = btn;
        // repaint sidebar
        SwingUtilities.invokeLater(() -> {
            Container p = btn.getParent();
            if (p != null) p.repaint();
        });
    }

    // ── Content area ──────────────────────────────────────────
    private JScrollPane buildContentPane() {
        contentArea = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                g.setColor(Theme.BG_DARK); g.fillRect(0,0,getWidth(),getHeight());
            }
        };
        contentArea.setOpaque(true);
        JScrollPane sp = new JScrollPane(contentArea);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getViewport().setBackground(Theme.BG_DARK);
        sp.getVerticalScrollBar().setBackground(Theme.BG_DARK);
        return sp;
    }

    private void showPanel(JPanel panel) {
        contentArea.removeAll();
        contentArea.add(panel, BorderLayout.CENTER);
        contentArea.revalidate();
        contentArea.repaint();
    }

    // ── Status bar ────────────────────────────────────────────
    private JPanel buildStatusBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(new Color(10,14,30));
        bar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1,0,0,0, Theme.BORDER),
            BorderFactory.createEmptyBorder(5,14,5,14)
        ));
        bar.setPreferredSize(new Dimension(0, 30));

        statusLabel = new JLabel("  Section: Dashboard");
        statusLabel.setFont(Theme.FONT_SMALL);
        statusLabel.setForeground(Theme.TEXT_MUTED);

        JLabel dbStatus = new JLabel();
        dbStatus.setFont(Theme.FONT_SMALL);
        try {
            com.sgms.db.DatabaseConnection.getConnection();
            dbStatus.setText("● DB Connected  ");
            dbStatus.setForeground(Theme.ACCENT_GREEN);
        } catch (Exception e) {
            dbStatus.setText("● DB Disconnected — update DatabaseConnection.java  ");
            dbStatus.setForeground(Theme.ACCENT_RED);
        }

        bar.add(statusLabel, BorderLayout.WEST);
        bar.add(dbStatus, BorderLayout.EAST);
        return bar;
    }
}
