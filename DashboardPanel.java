package com.sgms.ui;

import com.sgms.db.DatabaseConnection;
import com.sgms.utils.Theme;
import com.sgms.utils.UIComponents;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.sql.*;

/**
 * Home dashboard — shows 4 stat cards + a welcome banner.
 */
public class DashboardPanel extends JPanel {

    public DashboardPanel() {
        setOpaque(false);
        setLayout(new BorderLayout(0, 20));
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        // Title
        JLabel title = UIComponents.sectionLabel("📊  Dashboard Overview");
        add(title, BorderLayout.NORTH);

        // Stat cards row
        JPanel cards = new JPanel(new GridLayout(1, 4, 18, 0));
        cards.setOpaque(false);
        cards.setPreferredSize(new Dimension(0, 120));

        cards.add(statCard("Total Students", fetchCount("SELECT COUNT(*) FROM students"), Theme.ACCENT));
        cards.add(statCard("Departments",    fetchCount("SELECT COUNT(*) FROM departments"), Theme.ACCENT_GREEN));
        cards.add(statCard("Subjects",       fetchCount("SELECT COUNT(*) FROM subjects"), Theme.ACCENT_YELLOW));
        cards.add(statCard("Grade Records",  fetchCount("SELECT COUNT(*) FROM grades"), Theme.ACCENT_RED));

        add(cards, BorderLayout.CENTER);

        // Recent activity table
        JPanel bottom = new JPanel(new BorderLayout(0, 8));
        bottom.setOpaque(false);
        JLabel recTitle = new JLabel("Recent Grade Entries");
        recTitle.setFont(Theme.FONT_HEADING);
        recTitle.setForeground(Theme.TEXT_MUTED);
        bottom.add(recTitle, BorderLayout.NORTH);
        bottom.add(buildRecentTable(), BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
    }

    private JPanel statCard(String label, String value, Color accent) {
        JPanel card = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // gradient fill
                GradientPaint gp = new GradientPaint(0, 0, Theme.BG_PANEL, getWidth(), getHeight(),
                        new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 40));
                g2.setPaint(gp);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 14, 14));

                // left accent bar
                g2.setColor(accent);
                g2.fillRoundRect(0, 20, 5, getHeight()-40, 4, 4);

                g2.dispose();
                super.paintComponent(g);
            }
        };
        card.setOpaque(false);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 80), 1, true),
                BorderFactory.createEmptyBorder(14, 18, 14, 14)
        ));
        card.setLayout(new BorderLayout(0, 6));

        JLabel val = new JLabel(value);
        val.setFont(new Font("Segoe UI", Font.BOLD, 36));
        val.setForeground(accent);

        JLabel lbl = new JLabel(label);
        lbl.setFont(Theme.FONT_SMALL);
        lbl.setForeground(Theme.TEXT_MUTED);

        card.add(val, BorderLayout.CENTER);
        card.add(lbl, BorderLayout.SOUTH);
        return card;
    }

    private JScrollPane buildRecentTable() {
        String[] cols = {"Roll No", "Student Name", "Subject", "Marks", "Grade", "Exam Type", "Date"};
        javax.swing.table.DefaultTableModel model = new javax.swing.table.DefaultTableModel(cols, 0);

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                "SELECT s.roll_number, CONCAT(s.first_name,' ',s.last_name), sub.subject_name, " +
                "g.marks_obtained, g.grade_letter, g.exam_type, g.exam_date " +
                "FROM grades g " +
                "JOIN students s  ON g.student_id  = s.student_id " +
                "JOIN subjects sub ON g.subject_id = sub.subject_id " +
                "ORDER BY g.created_at DESC LIMIT 8");
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getString(1), rs.getString(2), rs.getString(3),
                    rs.getString(4), rs.getString(5), rs.getString(6), rs.getString(7)
                });
            }
        } catch (SQLException e) {
            model.addRow(new Object[]{"--","DB not connected","--","--","--","--","--"});
        }

        JTable table = UIComponents.createDarkTable(model);
        JScrollPane sp = UIComponents.darkScroll(table);
        sp.setPreferredSize(new Dimension(0, 220));
        return sp;
    }

    private String fetchCount(String sql) {
        try (Connection con = DatabaseConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) return String.valueOf(rs.getInt(1));
        } catch (SQLException ignored) {}
        return "N/A";
    }
}
