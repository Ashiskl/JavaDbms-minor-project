package com.sgms.ui;

import com.sgms.db.DatabaseConnection;
import com.sgms.utils.Theme;
import com.sgms.utils.UIComponents;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

/**
 * Panel to add, view and delete grade records.
 */
public class GradePanel extends JPanel {

    private JTable table;
    private DefaultTableModel model;

    private JComboBox<String> cbStudent, cbSubject, cbExamType;
    private JTextField tfMarks, tfMaxMarks, tfDate, tfYear, tfRemarks;

    private static final String[] COLS = {
        "ID","Roll No","Student","Subject","Marks","Max","Grade","Type","Date","Year"
    };

    public GradePanel() {
        setOpaque(false);
        setLayout(new BorderLayout(0,0));
        setBorder(BorderFactory.createEmptyBorder(24,28,24,28));

        add(UIComponents.sectionLabel("📝  Grade Management"), BorderLayout.NORTH);
        add(buildForm(), BorderLayout.WEST);
        add(buildTableArea(), BorderLayout.CENTER);
        loadData();
    }

    private JPanel buildForm() {
        JPanel card = UIComponents.cardPanel();
        card.setLayout(new GridBagLayout());
        card.setPreferredSize(new Dimension(270,0));

        GridBagConstraints g = new GridBagConstraints();
        g.fill=GridBagConstraints.HORIZONTAL; g.insets=new Insets(5,0,5,0);
        g.weightx=1; g.gridx=0;

        JLabel title = new JLabel("Add Grade Entry");
        title.setFont(Theme.FONT_HEADING);
        title.setForeground(Theme.ACCENT);
        g.gridy=0; card.add(title,g);

        cbStudent  = new JComboBox<>(); styleCombo(cbStudent);
        cbSubject  = new JComboBox<>(); styleCombo(cbSubject);
        cbExamType = UIComponents.styledCombo(new String[]{"External","Internal","Practical"});
        tfMarks    = UIComponents.styledField("Marks Obtained *");
        tfMaxMarks = UIComponents.styledField("Max Marks (default 100)");
        tfDate     = UIComponents.styledField("Exam Date (YYYY-MM-DD)");
        tfYear     = UIComponents.styledField("Academic Year (e.g. 2024-25)");
        tfRemarks  = UIComponents.styledField("Remarks");

        loadStudentCombo(); loadSubjectCombo();

        int row=1;
        for (JComponent c : new JComponent[]{cbStudent,cbSubject,cbExamType,tfMarks,tfMaxMarks,tfDate,tfYear,tfRemarks}) {
            g.gridy=row++; card.add(c,g);
        }

        JPanel btnRow = new JPanel(new GridLayout(1,2,8,0));
        btnRow.setOpaque(false);
        UIComponents.RoundedButton btnSave = new UIComponents.RoundedButton("💾 Save", Theme.ACCENT_GREEN.darker());
        UIComponents.RoundedButton btnDel  = new UIComponents.RoundedButton("🗑 Delete", Theme.ACCENT_RED.darker());
        btnRow.add(btnSave); btnRow.add(btnDel);
        g.gridy=row++; card.add(btnRow,g);

        btnSave.addActionListener(e -> saveGrade());
        btnDel.addActionListener(e -> deleteGrade());
        return card;
    }

    private JPanel buildTableArea() {
        JPanel p = new JPanel(new BorderLayout(0,10));
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(0,16,0,0));

        // Filter bar
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT,8,0));
        bar.setOpaque(false);
        JComboBox<String> cbFilter = new JComboBox<>(new String[]{"All Students"});
        styleCombo(cbFilter);
        loadStudentFilter(cbFilter);
        UIComponents.RoundedButton btnFilter  = new UIComponents.RoundedButton("Filter", Theme.ACCENT.darker());
        UIComponents.RoundedButton btnRefresh = new UIComponents.RoundedButton("↻ All", new Color(60,60,90));
        bar.add(new JLabel("Filter:") {{ setForeground(Theme.TEXT_MUTED); setFont(Theme.FONT_BODY); }});
        bar.add(cbFilter); bar.add(btnFilter); bar.add(btnRefresh);

        btnFilter.addActionListener(e -> filterByStudent((String)cbFilter.getSelectedItem()));
        btnRefresh.addActionListener(e -> loadData());

        model = new DefaultTableModel(COLS,0);
        table = UIComponents.createDarkTable(model);

        p.add(bar, BorderLayout.NORTH);
        p.add(UIComponents.darkScroll(table), BorderLayout.CENTER);
        return p;
    }

    private void saveGrade() {
        String marksStr = tfMarks.getText().trim();
        if (marksStr.isEmpty()) {
            JOptionPane.showMessageDialog(this,"Enter marks obtained.","Validation",JOptionPane.WARNING_MESSAGE);
            return;
        }

        int studentId = getStudentId((String)cbStudent.getSelectedItem());
        int subjectId = getSubjectId((String)cbSubject.getSelectedItem());
        double marks  = Double.parseDouble(marksStr);
        double max    = tfMaxMarks.getText().trim().isEmpty() ? 100 : Double.parseDouble(tfMaxMarks.getText().trim());
        String grade  = computeGrade(marks, max);

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                "INSERT INTO grades (student_id,subject_id,marks_obtained,max_marks,grade_letter,exam_type,exam_date,academic_year,remarks) " +
                "VALUES(?,?,?,?,?,?,?,?,?) " +
                "ON DUPLICATE KEY UPDATE marks_obtained=VALUES(marks_obtained),max_marks=VALUES(max_marks),grade_letter=VALUES(grade_letter),remarks=VALUES(remarks)")) {

            ps.setInt(1, studentId); ps.setInt(2, subjectId);
            ps.setDouble(3, marks); ps.setDouble(4, max);
            ps.setString(5, grade);
            ps.setString(6, (String)cbExamType.getSelectedItem());
            String d = tfDate.getText().trim();
            ps.setString(7, d.isEmpty() ? null : d);
            ps.setString(8, tfYear.getText().trim());
            ps.setString(9, tfRemarks.getText().trim());
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this,"Grade saved! Letter grade: "+grade,"Success",JOptionPane.INFORMATION_MESSAGE);
            clearForm(); loadData();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,"Error: "+e.getMessage(),"Error",JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteGrade() {
        int row = table.getSelectedRow();
        if (row<0) { JOptionPane.showMessageDialog(this,"Select a row first."); return; }
        int id = (int)model.getValueAt(row,0);
        if (JOptionPane.showConfirmDialog(this,"Delete this grade record?","Confirm",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION) return;
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM grades WHERE grade_id=?")) {
            ps.setInt(1,id); ps.executeUpdate(); loadData();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,"Error: "+e.getMessage());
        }
    }

    private void loadData() {
        model.setRowCount(0);
        try (Connection con = DatabaseConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(
                "SELECT g.grade_id, s.roll_number, CONCAT(s.first_name,' ',s.last_name), sub.subject_name, " +
                "g.marks_obtained, g.max_marks, g.grade_letter, g.exam_type, g.exam_date, g.academic_year " +
                "FROM grades g JOIN students s ON g.student_id=s.student_id " +
                "JOIN subjects sub ON g.subject_id=sub.subject_id ORDER BY g.created_at DESC")) {
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt(1),rs.getString(2),rs.getString(3),rs.getString(4),
                    rs.getDouble(5),rs.getDouble(6),rs.getString(7),rs.getString(8),
                    rs.getString(9),rs.getString(10)
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,"DB Error: "+e.getMessage());
        }
    }

    private void filterByStudent(String selection) {
        if (selection == null || selection.equals("All Students")) { loadData(); return; }
        String roll = selection.split(" - ")[0];
        model.setRowCount(0);
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                "SELECT g.grade_id, s.roll_number, CONCAT(s.first_name,' ',s.last_name), sub.subject_name, " +
                "g.marks_obtained, g.max_marks, g.grade_letter, g.exam_type, g.exam_date, g.academic_year " +
                "FROM grades g JOIN students s ON g.student_id=s.student_id " +
                "JOIN subjects sub ON g.subject_id=sub.subject_id WHERE s.roll_number=?")) {
            ps.setString(1, roll);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt(1),rs.getString(2),rs.getString(3),rs.getString(4),
                    rs.getDouble(5),rs.getDouble(6),rs.getString(7),rs.getString(8),
                    rs.getString(9),rs.getString(10)
                });
            }
        } catch (SQLException e) { e.printStackTrace(); }
    }

    private void loadStudentCombo() {
        cbStudent.addItem("Select Student");
        try (Connection con = DatabaseConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT roll_number, CONCAT(first_name,' ',last_name) FROM students ORDER BY roll_number")) {
            while (rs.next()) cbStudent.addItem(rs.getString(1)+" - "+rs.getString(2));
        } catch (SQLException ignored) {}
    }

    private void loadStudentFilter(JComboBox<String> cb) {
        try (Connection con = DatabaseConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT roll_number, CONCAT(first_name,' ',last_name) FROM students ORDER BY roll_number")) {
            while (rs.next()) cb.addItem(rs.getString(1)+" - "+rs.getString(2));
        } catch (SQLException ignored) {}
    }

    private void loadSubjectCombo() {
        cbSubject.addItem("Select Subject");
        try (Connection con = DatabaseConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT subject_code, subject_name FROM subjects ORDER BY subject_code")) {
            while (rs.next()) cbSubject.addItem(rs.getString(1)+" - "+rs.getString(2));
        } catch (SQLException ignored) {}
    }

    private int getStudentId(String s) {
        String roll = s.split(" - ")[0];
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT student_id FROM students WHERE roll_number=?")) {
            ps.setString(1, roll);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException ignored) {}
        return 1;
    }

    private int getSubjectId(String s) {
        String code = s.split(" - ")[0];
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT subject_id FROM subjects WHERE subject_code=?")) {
            ps.setString(1, code);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException ignored) {}
        return 1;
    }

    private String computeGrade(double marks, double max) {
        double pct = (marks/max)*100;
        if (pct>=90) return "O";
        if (pct>=80) return "A";
        if (pct>=70) return "B";
        if (pct>=60) return "C";
        if (pct>=50) return "D";
        return "F";
    }

    private void clearForm() {
        cbStudent.setSelectedIndex(0); cbSubject.setSelectedIndex(0);
        for (JTextField t : new JTextField[]{tfMarks,tfMaxMarks,tfDate,tfYear,tfRemarks}) t.setText("");
    }

    private void styleCombo(JComboBox<?> cb) {
        cb.setBackground(new Color(30,40,75));
        cb.setForeground(Theme.TEXT_PRIMARY);
        cb.setFont(Theme.FONT_BODY);
        cb.setPreferredSize(new Dimension(180,34));
    }
}
