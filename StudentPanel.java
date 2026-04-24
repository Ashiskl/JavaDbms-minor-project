package com.sgms.ui;

import com.sgms.db.DatabaseConnection;
import com.sgms.utils.Theme;
import com.sgms.utils.UIComponents;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

/**
 * Full CRUD panel for managing students.
 */
public class StudentPanel extends JPanel {

    private JTable table;
    private DefaultTableModel model;

    // Form fields
    private JTextField tfRoll, tfFirst, tfLast, tfEmail, tfPhone, tfYear;
    private JComboBox<String> cbDept, cbSem, cbStatus;

    private static final String[] COLS = {
        "ID", "Roll No", "First Name", "Last Name", "Email", "Phone", "Dept", "Sem", "Year", "Status"
    };

    public StudentPanel() {
        setOpaque(false);
        setLayout(new BorderLayout(0, 0));
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        add(UIComponents.sectionLabel("🎓  Student Management"), BorderLayout.NORTH);
        add(buildFormCard(), BorderLayout.WEST);
        add(buildTableArea(), BorderLayout.CENTER);

        loadData();
    }

    // ── Form ─────────────────────────────────────────────────
    private JPanel buildFormCard() {
        JPanel card = UIComponents.cardPanel();
        card.setLayout(new GridBagLayout());
        card.setPreferredSize(new Dimension(270, 0));

        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(5, 0, 5, 0);
        g.weightx = 1; g.gridx = 0;

        JLabel title = new JLabel("Add / Update Student");
        title.setFont(Theme.FONT_HEADING);
        title.setForeground(Theme.ACCENT);
        g.gridy = 0; card.add(title, g);

        tfRoll  = UIComponents.styledField("Roll Number *");
        tfFirst = UIComponents.styledField("First Name *");
        tfLast  = UIComponents.styledField("Last Name *");
        tfEmail = UIComponents.styledField("Email");
        tfPhone = UIComponents.styledField("Phone");
        tfYear  = UIComponents.styledField("Enrollment Year *");

        cbSem    = UIComponents.styledCombo(new String[]{"1","2","3","4","5","6","7","8"});
        cbStatus = UIComponents.styledCombo(new String[]{"Active","Inactive","Graduated"});
        cbDept   = new JComboBox<>();
        cbDept.setBackground(new Color(30,40,75));
        cbDept.setForeground(Theme.TEXT_PRIMARY);
        cbDept.setFont(Theme.FONT_BODY);
        cbDept.setPreferredSize(new Dimension(180,34));
        loadDepts();

        int row = 1;
        for (JComponent c : new JComponent[]{tfRoll,tfFirst,tfLast,tfEmail,tfPhone,tfYear,cbDept,cbSem,cbStatus}) {
            g.gridy = row++; card.add(c, g);
        }

        JPanel btnRow = new JPanel(new GridLayout(1, 2, 8, 0));
        btnRow.setOpaque(false);
        UIComponents.RoundedButton btnSave = new UIComponents.RoundedButton("💾 Save", Theme.ACCENT_GREEN.darker());
        UIComponents.RoundedButton btnClear = new UIComponents.RoundedButton("✖ Clear", new Color(60,60,90));
        UIComponents.RoundedButton btnDelete = new UIComponents.RoundedButton("🗑 Delete", Theme.ACCENT_RED.darker());
        btnRow.add(btnSave); btnRow.add(btnClear);

        g.gridy = row++; card.add(btnRow, g);
        g.gridy = row++; card.add(btnDelete, g);

        btnSave.addActionListener(e -> saveStudent());
        btnClear.addActionListener(e -> clearForm());
        btnDelete.addActionListener(e -> deleteStudent());

        return card;
    }

    // ── Table ─────────────────────────────────────────────────
    private JPanel buildTableArea() {
        JPanel p = new JPanel(new BorderLayout(0, 10));
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(0, 16, 0, 0));

        // Search bar
        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchBar.setOpaque(false);
        JTextField tfSearch = UIComponents.styledField("🔍  Search by name or roll...");
        tfSearch.setPreferredSize(new Dimension(280, 34));
        UIComponents.RoundedButton btnSearch = new UIComponents.RoundedButton("Search", Theme.ACCENT.darker());
        UIComponents.RoundedButton btnRefresh = new UIComponents.RoundedButton("↻ Refresh", new Color(60,60,90));
        searchBar.add(tfSearch); searchBar.add(btnSearch); searchBar.add(btnRefresh);

        btnSearch.addActionListener(e -> searchStudents(tfSearch.getText()));
        btnRefresh.addActionListener(e -> { tfSearch.setText(""); loadData(); });

        model = new DefaultTableModel(COLS, 0);
        table = UIComponents.createDarkTable(model);

        // Click to populate form
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) populateForm(table.getSelectedRow());
        });

        p.add(searchBar, BorderLayout.NORTH);
        p.add(UIComponents.darkScroll(table), BorderLayout.CENTER);
        return p;
    }

    // ── DB ops ────────────────────────────────────────────────
    private void loadData() {
        model.setRowCount(0);
        try (Connection con = DatabaseConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(
                "SELECT s.student_id, s.roll_number, s.first_name, s.last_name, " +
                "s.email, s.phone, d.dept_code, s.semester, s.enrollment_year, s.status " +
                "FROM students s LEFT JOIN departments d ON s.dept_id = d.dept_id " +
                "ORDER BY s.roll_number")) {
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt(1), rs.getString(2), rs.getString(3), rs.getString(4),
                    rs.getString(5), rs.getString(6), rs.getString(7),
                    rs.getInt(8), rs.getInt(9), rs.getString(10)
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "DB Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void saveStudent() {
        String roll = tfRoll.getText().trim();
        String first = tfFirst.getText().trim();
        String last  = tfLast.getText().trim();
        String year  = tfYear.getText().trim();

        if (roll.isEmpty() || first.isEmpty() || last.isEmpty() || year.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Fields marked * are required.", "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int deptId = getDeptId((String) cbDept.getSelectedItem());
        int sem    = Integer.parseInt((String) cbSem.getSelectedItem());

        try (Connection con = DatabaseConnection.getConnection()) {
            // check if roll exists → update, else insert
            PreparedStatement check = con.prepareStatement("SELECT student_id FROM students WHERE roll_number=?");
            check.setString(1, roll);
            ResultSet rs = check.executeQuery();

            if (rs.next()) {
                int id = rs.getInt(1);
                PreparedStatement upd = con.prepareStatement(
                    "UPDATE students SET first_name=?,last_name=?,email=?,phone=?,dept_id=?,semester=?,enrollment_year=?,status=? WHERE student_id=?");
                upd.setString(1, first); upd.setString(2, last);
                upd.setString(3, tfEmail.getText().trim()); upd.setString(4, tfPhone.getText().trim());
                upd.setInt(5, deptId); upd.setInt(6, sem);
                upd.setInt(7, Integer.parseInt(year));
                upd.setString(8, (String) cbStatus.getSelectedItem());
                upd.setInt(9, id);
                upd.executeUpdate();
                JOptionPane.showMessageDialog(this, "Student updated!", "Success", JOptionPane.INFORMATION_MESSAGE);
            } else {
                PreparedStatement ins = con.prepareStatement(
                    "INSERT INTO students (roll_number,first_name,last_name,email,phone,dept_id,semester,enrollment_year,status) VALUES(?,?,?,?,?,?,?,?,?)");
                ins.setString(1, roll); ins.setString(2, first); ins.setString(3, last);
                ins.setString(4, tfEmail.getText().trim()); ins.setString(5, tfPhone.getText().trim());
                ins.setInt(6, deptId); ins.setInt(7, sem); ins.setInt(8, Integer.parseInt(year));
                ins.setString(9, (String) cbStatus.getSelectedItem());
                ins.executeUpdate();
                JOptionPane.showMessageDialog(this, "Student added!", "Success", JOptionPane.INFORMATION_MESSAGE);
            }
            clearForm(); loadData();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteStudent() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a student first."); return; }
        int id = (int) model.getValueAt(row, 0);
        if (JOptionPane.showConfirmDialog(this, "Delete this student?", "Confirm", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM students WHERE student_id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
            clearForm(); loadData();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void searchStudents(String q) {
        model.setRowCount(0);
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                "SELECT s.student_id, s.roll_number, s.first_name, s.last_name, " +
                "s.email, s.phone, d.dept_code, s.semester, s.enrollment_year, s.status " +
                "FROM students s LEFT JOIN departments d ON s.dept_id=d.dept_id " +
                "WHERE s.roll_number LIKE ? OR s.first_name LIKE ? OR s.last_name LIKE ?")) {
            ps.setString(1, "%"+q+"%"); ps.setString(2, "%"+q+"%"); ps.setString(3, "%"+q+"%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt(1), rs.getString(2), rs.getString(3), rs.getString(4),
                    rs.getString(5), rs.getString(6), rs.getString(7),
                    rs.getInt(8), rs.getInt(9), rs.getString(10)
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Search error: " + e.getMessage());
        }
    }

    private void populateForm(int row) {
        tfRoll.setText((String) model.getValueAt(row, 1));
        tfFirst.setText((String) model.getValueAt(row, 2));
        tfLast.setText((String) model.getValueAt(row, 3));
        tfEmail.setText(model.getValueAt(row, 4) != null ? (String) model.getValueAt(row, 4) : "");
        tfPhone.setText(model.getValueAt(row, 5) != null ? (String) model.getValueAt(row, 5) : "");
        tfYear.setText(String.valueOf(model.getValueAt(row, 8)));
        cbSem.setSelectedItem(String.valueOf(model.getValueAt(row, 7)));
        cbStatus.setSelectedItem(model.getValueAt(row, 9));
    }

    private void clearForm() {
        for (JTextField tf : new JTextField[]{tfRoll,tfFirst,tfLast,tfEmail,tfPhone,tfYear}) tf.setText("");
        cbSem.setSelectedIndex(0); cbStatus.setSelectedIndex(0);
        table.clearSelection();
    }

    private void loadDepts() {
        cbDept.addItem("Select Department");
        try (Connection con = DatabaseConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT dept_name FROM departments ORDER BY dept_name")) {
            while (rs.next()) cbDept.addItem(rs.getString(1));
        } catch (SQLException ignored) {}
    }

    private int getDeptId(String name) {
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT dept_id FROM departments WHERE dept_name=?")) {
            ps.setString(1, name);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException ignored) {}
        return 1;
    }
}
