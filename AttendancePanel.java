package com.sgms.ui;

import com.sgms.db.DatabaseConnection;
import com.sgms.utils.Theme;
import com.sgms.utils.UIComponents;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

/**
 * Panel to manage student attendance per subject.
 */
public class AttendancePanel extends JPanel {

    private JTable table;
    private DefaultTableModel model;
    private JComboBox<String> cbStudent, cbSubject;
    private JTextField tfPresent, tfTotal, tfYear;

    private static final String[] COLS = {
        "ID","Roll No","Student Name","Subject","Present","Total","Percentage %","Year"
    };

    public AttendancePanel() {
        setOpaque(false);
        setLayout(new BorderLayout(0,0));
        setBorder(BorderFactory.createEmptyBorder(24,28,24,28));

        add(UIComponents.sectionLabel("📅  Attendance Management"), BorderLayout.NORTH);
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

        JLabel lbl = new JLabel("Update Attendance");
        lbl.setFont(Theme.FONT_HEADING); lbl.setForeground(Theme.ACCENT_GREEN);
        g.gridy=0; card.add(lbl,g);

        cbStudent = new JComboBox<>(); styleCombo(cbStudent); loadStudents();
        cbSubject = new JComboBox<>(); styleCombo(cbSubject); loadSubjects();
        tfPresent = UIComponents.styledField("Present Days *");
        tfTotal   = UIComponents.styledField("Total Days *");
        tfYear    = UIComponents.styledField("Academic Year (e.g. 2024-25)");

        int row=1;
        for (JComponent c : new JComponent[]{cbStudent,cbSubject,tfPresent,tfTotal,tfYear}) {
            g.gridy=row++; card.add(c,g);
        }

        // Mini % indicator label
        JLabel pctLabel = new JLabel("Percentage: —");
        pctLabel.setFont(Theme.FONT_HEADING);
        pctLabel.setForeground(Theme.ACCENT_YELLOW);
        g.gridy=row++; card.add(pctLabel,g);

        // Live compute
        // Live compute
javax.swing.event.DocumentListener dl = new javax.swing.event.DocumentListener() {
    @Override
    public void changedUpdate(javax.swing.event.DocumentEvent e) {
        updatePct(pctLabel);
    }

    @Override
    public void removeUpdate(javax.swing.event.DocumentEvent e) {
        updatePct(pctLabel);
    }

    @Override
    public void insertUpdate(javax.swing.event.DocumentEvent e) {
        updatePct(pctLabel);
    }
};
        tfPresent.getDocument().addDocumentListener(dl);
        tfTotal.getDocument().addDocumentListener(dl);

        JPanel btnRow = new JPanel(new GridLayout(1,2,8,0));
        btnRow.setOpaque(false);
        UIComponents.RoundedButton btnSave = new UIComponents.RoundedButton("💾 Save", Theme.ACCENT_GREEN.darker());
        UIComponents.RoundedButton btnDel  = new UIComponents.RoundedButton("🗑 Delete", Theme.ACCENT_RED.darker());
        btnRow.add(btnSave); btnRow.add(btnDel);
        g.gridy=row++; card.add(btnRow,g);

        btnSave.addActionListener(e -> saveAttendance());
        btnDel.addActionListener(e -> deleteAttendance());
        return card;
    }

    private void updatePct(JLabel label) {
        try {
            double p = Double.parseDouble(tfPresent.getText().trim());
            double t = Double.parseDouble(tfTotal.getText().trim());
            if (t>0) {
                double pct = (p/t)*100;
                label.setText(String.format("Percentage: %.1f%%", pct));
                label.setForeground(pct>=75 ? Theme.ACCENT_GREEN : Theme.ACCENT_RED);
            }
        } catch (NumberFormatException ignored) { label.setText("Percentage: —"); label.setForeground(Theme.ACCENT_YELLOW); }
    }

    private JPanel buildTableArea() {
        JPanel p = new JPanel(new BorderLayout(0,10));
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(0,16,0,0));

        // Low attendance warning banner
        JLabel warn = new JLabel("⚠  Students with <75% attendance are shown in red");
        warn.setFont(Theme.FONT_SMALL); warn.setForeground(Theme.ACCENT_RED);
        warn.setBorder(BorderFactory.createEmptyBorder(0,0,6,0));

        model = new DefaultTableModel(COLS,0);
        table = new JTable(model) {
            @Override public boolean isCellEditable(int r,int c){return false;}
            @Override public Component prepareRenderer(javax.swing.table.TableCellRenderer r, int row, int col) {
                Component c = super.prepareRenderer(r,row,col);
                Object pctObj = model.getValueAt(row,6);
                double pct=0;
                try { pct = Double.parseDouble(pctObj.toString()); } catch(Exception ignored){}
                if (isRowSelected(row)) {
                    c.setBackground(Theme.ACCENT.darker()); c.setForeground(Color.WHITE);
                } else if (pct < 75 && pct > 0) {
                    c.setBackground(new Color(80,20,20)); c.setForeground(new Color(255,150,150));
                } else {
                    c.setBackground(row%2==0?Theme.BG_PANEL:Theme.TABLE_ROW_ALT); c.setForeground(Theme.TEXT_PRIMARY);
                }
                return c;
            }
        };
        table.setFont(Theme.FONT_BODY);
        table.setRowHeight(Theme.ROW_H);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0,4));
        table.setBackground(Theme.BG_PANEL);
        javax.swing.table.JTableHeader header = table.getTableHeader();
        header.setBackground(Theme.TABLE_HEADER); header.setForeground(Theme.ACCENT_GREEN);
        header.setFont(Theme.FONT_HEADING);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow()>=0) {
                int row = table.getSelectedRow();
                tfPresent.setText(String.valueOf(model.getValueAt(row,4)));
                tfTotal.setText(String.valueOf(model.getValueAt(row,5)));
                tfYear.setText(String.valueOf(model.getValueAt(row,7)));
            }
        });

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(warn,BorderLayout.CENTER);
        UIComponents.RoundedButton refresh = new UIComponents.RoundedButton("↻ Refresh", new Color(60,60,90));
        refresh.addActionListener(e->loadData());
        top.add(refresh,BorderLayout.EAST);

        p.add(top, BorderLayout.NORTH);
        p.add(UIComponents.darkScroll(table), BorderLayout.CENTER);
        return p;
    }

    private void saveAttendance() {
        try {
            int present = Integer.parseInt(tfPresent.getText().trim());
            int total   = Integer.parseInt(tfTotal.getText().trim());
            String year = tfYear.getText().trim();
            int sid = getSid((String)cbStudent.getSelectedItem());
            int subId = getSubId((String)cbSubject.getSelectedItem());

            try (Connection con = DatabaseConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO attendance (student_id,subject_id,present_days,total_days,academic_year) VALUES(?,?,?,?,?) " +
                    "ON DUPLICATE KEY UPDATE present_days=VALUES(present_days),total_days=VALUES(total_days)")) {
                ps.setInt(1,sid); ps.setInt(2,subId); ps.setInt(3,present); ps.setInt(4,total); ps.setString(5,year);
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this,"Attendance saved!","Success",JOptionPane.INFORMATION_MESSAGE);
                loadData();
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,"Enter valid numbers.","Validation",JOptionPane.WARNING_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,"Error: "+e.getMessage());
        }
    }

    private void deleteAttendance() {
        int row = table.getSelectedRow();
        if (row<0) { JOptionPane.showMessageDialog(this,"Select a row first."); return; }
        int id = (int)model.getValueAt(row,0);
        if (JOptionPane.showConfirmDialog(this,"Delete this record?","Confirm",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION) return;
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM attendance WHERE attendance_id=?")) {
            ps.setInt(1,id); ps.executeUpdate(); loadData();
        } catch (SQLException e) { JOptionPane.showMessageDialog(this,"Error: "+e.getMessage()); }
    }

    private void loadData() {
        model.setRowCount(0);
        try (Connection con = DatabaseConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(
                "SELECT a.attendance_id, s.roll_number, CONCAT(s.first_name,' ',s.last_name), sub.subject_name, " +
                "a.present_days, a.total_days, ROUND(a.percentage,2), a.academic_year " +
                "FROM attendance a JOIN students s ON a.student_id=s.student_id " +
                "JOIN subjects sub ON a.subject_id=sub.subject_id ORDER BY a.percentage ASC")) {
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt(1),rs.getString(2),rs.getString(3),rs.getString(4),
                    rs.getInt(5),rs.getInt(6),rs.getDouble(7),rs.getString(8)
                });
            }
        } catch (SQLException e) { JOptionPane.showMessageDialog(this,"DB Error: "+e.getMessage()); }
    }

    private void loadStudents() {
        cbStudent.addItem("Select Student");
        try (Connection con = DatabaseConnection.getConnection(); Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT roll_number, CONCAT(first_name,' ',last_name) FROM students ORDER BY roll_number")) {
            while (rs.next()) cbStudent.addItem(rs.getString(1)+" - "+rs.getString(2));
        } catch (SQLException ignored) {}
    }

    private void loadSubjects() {
        cbSubject.addItem("Select Subject");
        try (Connection con = DatabaseConnection.getConnection(); Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT subject_code, subject_name FROM subjects ORDER BY subject_code")) {
            while (rs.next()) cbSubject.addItem(rs.getString(1)+" - "+rs.getString(2));
        } catch (SQLException ignored) {}
    }

    private int getSid(String s) {
        String roll = s.split(" - ")[0];
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT student_id FROM students WHERE roll_number=?")) {
            ps.setString(1,roll); ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException ignored) {}
        return 1;
    }

    private int getSubId(String s) {
        String code = s.split(" - ")[0];
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT subject_id FROM subjects WHERE subject_code=?")) {
            ps.setString(1,code); ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException ignored) {}
        return 1;
    }

    private void styleCombo(JComboBox<?> cb) {
        cb.setBackground(new Color(30,40,75)); cb.setForeground(Theme.TEXT_PRIMARY);
        cb.setFont(Theme.FONT_BODY); cb.setPreferredSize(new Dimension(180,34));
    }
}
