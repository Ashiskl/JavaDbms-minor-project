package com.sgms.ui;

import com.sgms.db.DatabaseConnection;
import com.sgms.utils.Theme;
import com.sgms.utils.UIComponents;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

/**
 * Report panel showing per-student performance summary.
 */
public class ReportPanel extends JPanel {

    private JTable table;
    private DefaultTableModel model;
    private JTextArea reportArea;

    private static final String[] COLS = {
        "Roll No", "Student Name", "Department", "Semester", "Subjects Taken", "Avg Marks", "Top Grade", "Avg Attendance %"
    };

    public ReportPanel() {
        setOpaque(false);
        setLayout(new BorderLayout(0, 14));
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        add(UIComponents.sectionLabel("📈  Performance Reports"), BorderLayout.NORTH);
        add(buildTopControls(), BorderLayout.NORTH); // overwritten, use split
        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, buildTableSection(), buildDetailSection());
        split.setOpaque(false);
        split.setDividerSize(6);
        split.setResizeWeight(0.65);
        split.setBackground(Theme.BG_DARK);
        add(split, BorderLayout.CENTER);
        loadReport();
    }

    private JPanel buildTopControls() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        p.setOpaque(false);

        JLabel lbl = UIComponents.sectionLabel("📈  Performance Reports");
        lbl.setBorder(BorderFactory.createEmptyBorder(0,0,0,20));

        UIComponents.RoundedButton btnLoad    = new UIComponents.RoundedButton("🔄 Load Report", Theme.ACCENT.darker());
        UIComponents.RoundedButton btnToppers = new UIComponents.RoundedButton("🏆 Toppers", Theme.ACCENT_YELLOW.darker());
        UIComponents.RoundedButton btnFail    = new UIComponents.RoundedButton("⚠ At Risk", Theme.ACCENT_RED.darker());

        p.add(lbl);
        p.add(btnLoad); p.add(btnToppers); p.add(btnFail);

        btnLoad.addActionListener(e -> loadReport());
        btnToppers.addActionListener(e -> loadToppers());
        btnFail.addActionListener(e -> loadAtRisk());
        return p;
    }

    private JPanel buildTableSection() {
        JPanel p = new JPanel(new BorderLayout(0,10));
        p.setOpaque(false);

        JPanel bar = buildTopControls();
        model = new DefaultTableModel(COLS, 0);
        table = UIComponents.createDarkTable(model);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                String roll = (String) model.getValueAt(table.getSelectedRow(), 0);
                showStudentDetail(roll);
            }
        });

        p.add(bar, BorderLayout.NORTH);
        p.add(UIComponents.darkScroll(table), BorderLayout.CENTER);
        return p;
    }

    private JPanel buildDetailSection() {
        JPanel p = UIComponents.cardPanel();
        p.setLayout(new BorderLayout(0,8));

        JLabel title = new JLabel("📋  Student Detail Report  (click a row above)");
        title.setFont(Theme.FONT_HEADING); title.setForeground(Theme.ACCENT);
        p.add(title, BorderLayout.NORTH);

        reportArea = new JTextArea();
        reportArea.setEditable(false);
        reportArea.setBackground(new Color(16, 22, 50));
        reportArea.setForeground(Theme.TEXT_PRIMARY);
        reportArea.setFont(new Font("Consolas", Font.PLAIN, 13));
        reportArea.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        reportArea.setText("  Select a student from the table above to view their detailed report.");

        p.add(UIComponents.darkScroll(reportArea), BorderLayout.CENTER);
        return p;
    }

    // ── Data ──────────────────────────────────────────────────

    private void loadReport() {
        model.setRowCount(0);
        try (Connection con = DatabaseConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(
                "SELECT s.roll_number, CONCAT(s.first_name,' ',s.last_name), d.dept_name, s.semester, " +
                "COUNT(DISTINCT g.grade_id) AS subjects_taken, " +
                "ROUND(AVG(g.marks_obtained / g.max_marks * 100),1) AS avg_pct, " +
                "MIN(g.grade_letter) AS top_grade, " +
                "ROUND(AVG(a.percentage),1) AS avg_att " +
                "FROM students s " +
                "LEFT JOIN departments d ON s.dept_id=d.dept_id " +
                "LEFT JOIN grades g ON s.student_id=g.student_id " +
                "LEFT JOIN attendance a ON s.student_id=a.student_id " +
                "GROUP BY s.student_id ORDER BY avg_pct DESC")) {
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getString(1), rs.getString(2), rs.getString(3), rs.getInt(4),
                    rs.getInt(5),
                    rs.getString(6) != null ? rs.getString(6)+"%" : "N/A",
                    rs.getString(7) != null ? rs.getString(7) : "N/A",
                    rs.getString(8) != null ? rs.getString(8)+"%" : "N/A"
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "DB Error: "+e.getMessage());
        }
    }

    private void loadToppers() {
        model.setRowCount(0);
        try (Connection con = DatabaseConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(
                "SELECT s.roll_number, CONCAT(s.first_name,' ',s.last_name), d.dept_name, s.semester, " +
                "COUNT(DISTINCT g.grade_id), ROUND(AVG(g.marks_obtained/g.max_marks*100),1), " +
                "MIN(g.grade_letter), ROUND(AVG(a.percentage),1) " +
                "FROM students s LEFT JOIN departments d ON s.dept_id=d.dept_id " +
                "LEFT JOIN grades g ON s.student_id=g.student_id " +
                "LEFT JOIN attendance a ON s.student_id=a.student_id " +
                "GROUP BY s.student_id HAVING avg_pct >= 80 ORDER BY avg_pct DESC")) {
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getString(1),rs.getString(2),rs.getString(3),rs.getInt(4),
                    rs.getInt(5),rs.getString(6)+"%",rs.getString(7),
                    rs.getString(8)!=null?rs.getString(8)+"%":"N/A"
                });
            }
            if (model.getRowCount()==0)
                JOptionPane.showMessageDialog(this,"No toppers found (avg ≥80%)","Info",JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException e) { JOptionPane.showMessageDialog(this,"DB Error: "+e.getMessage()); }
    }

    private void loadAtRisk() {
        model.setRowCount(0);
        try (Connection con = DatabaseConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(
                "SELECT s.roll_number, CONCAT(s.first_name,' ',s.last_name), d.dept_name, s.semester, " +
                "COUNT(DISTINCT g.grade_id), ROUND(AVG(g.marks_obtained/g.max_marks*100),1), " +
                "MIN(g.grade_letter), ROUND(AVG(a.percentage),1) " +
                "FROM students s LEFT JOIN departments d ON s.dept_id=d.dept_id " +
                "LEFT JOIN grades g ON s.student_id=g.student_id " +
                "LEFT JOIN attendance a ON s.student_id=a.student_id " +
                "GROUP BY s.student_id HAVING avg_pct < 60 OR avg_att < 75 ORDER BY avg_pct ASC")) {
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getString(1),rs.getString(2),rs.getString(3),rs.getInt(4),
                    rs.getInt(5),rs.getString(6)!=null?rs.getString(6)+"%":"N/A",
                    rs.getString(7)!=null?rs.getString(7):"N/A",
                    rs.getString(8)!=null?rs.getString(8)+"%":"N/A"
                });
            }
        } catch (SQLException e) { JOptionPane.showMessageDialog(this,"DB Error: "+e.getMessage()); }
    }

    private void showStudentDetail(String roll) {
        StringBuilder sb = new StringBuilder();
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                "SELECT s.roll_number, CONCAT(s.first_name,' ',s.last_name) AS name, " +
                "s.email, s.phone, d.dept_name, s.semester, s.enrollment_year, s.status " +
                "FROM students s LEFT JOIN departments d ON s.dept_id=d.dept_id WHERE s.roll_number=?")) {
            ps.setString(1, roll);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                sb.append("═══════════════════════════════════════════════\n");
                sb.append("  STUDENT PROFILE\n");
                sb.append("═══════════════════════════════════════════════\n");
                sb.append(String.format("  Roll Number   : %s%n", rs.getString(1)));
                sb.append(String.format("  Name          : %s%n", rs.getString(2)));
                sb.append(String.format("  Email         : %s%n", rs.getString(3)));
                sb.append(String.format("  Phone         : %s%n", rs.getString(4)));
                sb.append(String.format("  Department    : %s%n", rs.getString(5)));
                sb.append(String.format("  Semester      : %d%n", rs.getInt(6)));
                sb.append(String.format("  Enrolled Year : %d%n", rs.getInt(7)));
                sb.append(String.format("  Status        : %s%n", rs.getString(8)));
            }
        } catch (SQLException e) { sb.append("Error: ").append(e.getMessage()); }

        // Grades detail
        sb.append("\n───────────────────────────────────────────────\n");
        sb.append("  GRADE DETAILS\n");
        sb.append("───────────────────────────────────────────────\n");
        sb.append(String.format("  %-30s %-8s %-6s %-10s%n","Subject","Marks","Grade","Type"));
        sb.append("  " + "─".repeat(56) + "\n");
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                "SELECT sub.subject_name, g.marks_obtained, g.max_marks, g.grade_letter, g.exam_type " +
                "FROM grades g JOIN students s ON g.student_id=s.student_id " +
                "JOIN subjects sub ON g.subject_id=sub.subject_id WHERE s.roll_number=?")) {
            ps.setString(1, roll);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                sb.append(String.format("  %-30s %.0f/%-5.0f  %-4s   %s%n",
                    rs.getString(1), rs.getDouble(2), rs.getDouble(3), rs.getString(4), rs.getString(5)));
            }
        } catch (SQLException e) { sb.append("Error: ").append(e.getMessage()); }

        reportArea.setText(sb.toString());
        reportArea.setCaretPosition(0);
    }
}
