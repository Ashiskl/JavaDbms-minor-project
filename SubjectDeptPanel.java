package com.sgms.ui;

import com.sgms.db.DatabaseConnection;
import com.sgms.utils.Theme;
import com.sgms.utils.UIComponents;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

/**
 * Tabbed panel for managing Subjects and Departments.
 */
public class SubjectDeptPanel extends JPanel {

    public SubjectDeptPanel() {
        setOpaque(false);
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(24,28,24,28));

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(Theme.FONT_HEADING);
        tabs.setBackground(Theme.BG_PANEL);
        tabs.setForeground(Theme.TEXT_PRIMARY);
        tabs.setOpaque(false);

        tabs.addTab("📚  Subjects",    buildSubjectPanel());
        tabs.addTab("🏫  Departments", buildDeptPanel());

        // style tabs
        tabs.setUI(new javax.swing.plaf.basic.BasicTabbedPaneUI() {
            @Override protected void installDefaults() { super.installDefaults(); lightHighlight = Theme.BORDER; shadow = Theme.BORDER; darkShadow = Theme.BG_DARK; focus = Theme.ACCENT; }
        });

        add(UIComponents.sectionLabel("📚  Subjects & Departments"), BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
    }

    // ════════════════════════════════════════
    // SUBJECT TAB
    // ════════════════════════════════════════
    private JPanel buildSubjectPanel() {
        JPanel outer = new JPanel(new BorderLayout(16,0));
        outer.setOpaque(false);

        // Form
        JPanel card = UIComponents.cardPanel();
        card.setLayout(new GridBagLayout());
        card.setPreferredSize(new Dimension(260,0));
        GridBagConstraints g = new GridBagConstraints();
        g.fill=GridBagConstraints.HORIZONTAL; g.insets=new Insets(5,0,5,0); g.weightx=1; g.gridx=0;

        JTextField tfCode = UIComponents.styledField("Subject Code *");
        JTextField tfName = UIComponents.styledField("Subject Name *");
        JTextField tfSem  = UIComponents.styledField("Semester *");
        JTextField tfCred = UIComponents.styledField("Credits");
        JComboBox<String> cbType  = UIComponents.styledCombo(new String[]{"Theory","Practical","Elective"});
        JComboBox<String> cbDept  = new JComboBox<>();
        cbDept.setBackground(new Color(30,40,75)); cbDept.setForeground(Theme.TEXT_PRIMARY); cbDept.setFont(Theme.FONT_BODY);
        loadDepts(cbDept);

        String[] labels = {"Code","Name","Semester","Credits","Type","Dept"};
        JComponent[] fields = {tfCode,tfName,tfSem,tfCred,cbType,cbDept};
        JLabel formTitle = new JLabel("Add Subject");
        formTitle.setFont(Theme.FONT_HEADING); formTitle.setForeground(Theme.ACCENT);
        g.gridy=0; card.add(formTitle,g);
        for (int i=0;i<fields.length;i++) { g.gridy=i+1; card.add(fields[i],g); }

        // Table
        String[] cols = {"ID","Code","Name","Dept","Semester","Credits","Type"};
        DefaultTableModel model = new DefaultTableModel(cols,0);
        JTable table = UIComponents.createDarkTable(model);

        Runnable loadSubjects = () -> {
            model.setRowCount(0);
            try (Connection con = DatabaseConnection.getConnection(); Statement st = con.createStatement();
                 ResultSet rs = st.executeQuery("SELECT s.subject_id,s.subject_code,s.subject_name,d.dept_code,s.semester,s.credits,s.subject_type FROM subjects s LEFT JOIN departments d ON s.dept_id=d.dept_id ORDER BY s.subject_code")) {
                while (rs.next()) model.addRow(new Object[]{rs.getInt(1),rs.getString(2),rs.getString(3),rs.getString(4),rs.getInt(5),rs.getInt(6),rs.getString(7)});
            } catch (SQLException e) { JOptionPane.showMessageDialog(null,"DB Error: "+e.getMessage()); }
        };
        loadSubjects.run();

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow()>=0) {
                int r=table.getSelectedRow();
                tfCode.setText((String)model.getValueAt(r,1));
                tfName.setText((String)model.getValueAt(r,2));
                tfSem.setText(String.valueOf(model.getValueAt(r,4)));
                tfCred.setText(String.valueOf(model.getValueAt(r,5)));
                cbType.setSelectedItem(model.getValueAt(r,6));
            }
        });

        JPanel btnRow = new JPanel(new GridLayout(1,3,6,0));
        btnRow.setOpaque(false);
        UIComponents.RoundedButton btnSave = new UIComponents.RoundedButton("💾 Save", Theme.ACCENT_GREEN.darker());
        UIComponents.RoundedButton btnDel  = new UIComponents.RoundedButton("🗑 Delete", Theme.ACCENT_RED.darker());
        UIComponents.RoundedButton btnClr  = new UIComponents.RoundedButton("✖ Clear", new Color(60,60,90));
        btnRow.add(btnSave); btnRow.add(btnDel); btnRow.add(btnClr);
        g.gridy=8; card.add(btnRow,g);

        btnSave.addActionListener(e -> {
            String code = tfCode.getText().trim(), name=tfName.getText().trim();
            if (code.isEmpty()||name.isEmpty()||tfSem.getText().trim().isEmpty()) { JOptionPane.showMessageDialog(null,"Required fields missing."); return; }
            try (Connection con = DatabaseConnection.getConnection();
                 PreparedStatement check = con.prepareStatement("SELECT subject_id FROM subjects WHERE subject_code=?")) {
                check.setString(1,code); ResultSet rs = check.executeQuery();
                int deptId = getDeptId((String)cbDept.getSelectedItem(), con);
                if (rs.next()) {
                    PreparedStatement upd = con.prepareStatement("UPDATE subjects SET subject_name=?,dept_id=?,semester=?,credits=?,subject_type=? WHERE subject_code=?");
                    upd.setString(1,name); upd.setInt(2,deptId); upd.setInt(3,Integer.parseInt(tfSem.getText().trim()));
                    upd.setInt(4,tfCred.getText().trim().isEmpty()?3:Integer.parseInt(tfCred.getText().trim()));
                    upd.setString(5,(String)cbType.getSelectedItem()); upd.setString(6,code); upd.executeUpdate();
                } else {
                    PreparedStatement ins = con.prepareStatement("INSERT INTO subjects(subject_code,subject_name,dept_id,semester,credits,subject_type) VALUES(?,?,?,?,?,?)");
                    ins.setString(1,code); ins.setString(2,name); ins.setInt(3,deptId);
                    ins.setInt(4,Integer.parseInt(tfSem.getText().trim()));
                    ins.setInt(5,tfCred.getText().trim().isEmpty()?3:Integer.parseInt(tfCred.getText().trim()));
                    ins.setString(6,(String)cbType.getSelectedItem()); ins.executeUpdate();
                }
                JOptionPane.showMessageDialog(null,"Subject saved!","OK",JOptionPane.INFORMATION_MESSAGE);
                for (JTextField t:new JTextField[]{tfCode,tfName,tfSem,tfCred}) t.setText("");
                loadSubjects.run();
            } catch (SQLException ex) { JOptionPane.showMessageDialog(null,"Error: "+ex.getMessage()); }
        });

        btnDel.addActionListener(e -> {
            int row = table.getSelectedRow(); if(row<0){JOptionPane.showMessageDialog(null,"Select a row.");return;}
            int id=(int)model.getValueAt(row,0);
            if(JOptionPane.showConfirmDialog(null,"Delete subject?","Confirm",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION)return;
            try(Connection con=DatabaseConnection.getConnection();PreparedStatement ps=con.prepareStatement("DELETE FROM subjects WHERE subject_id=?")){ps.setInt(1,id);ps.executeUpdate();loadSubjects.run();}catch(SQLException ex){JOptionPane.showMessageDialog(null,"Error: "+ex.getMessage());}
        });

        btnClr.addActionListener(e -> { for(JTextField t:new JTextField[]{tfCode,tfName,tfSem,tfCred})t.setText(""); table.clearSelection(); });

        outer.add(card, BorderLayout.WEST);
        outer.add(UIComponents.darkScroll(table), BorderLayout.CENTER);
        return outer;
    }

    // ════════════════════════════════════════
    // DEPARTMENT TAB
    // ════════════════════════════════════════
    private JPanel buildDeptPanel() {
        JPanel outer = new JPanel(new BorderLayout(16,0));
        outer.setOpaque(false);

        JPanel card = UIComponents.cardPanel();
        card.setLayout(new GridBagLayout());
        card.setPreferredSize(new Dimension(260,0));
        GridBagConstraints g = new GridBagConstraints();
        g.fill=GridBagConstraints.HORIZONTAL; g.insets=new Insets(5,0,5,0); g.weightx=1; g.gridx=0;

        JLabel ft = new JLabel("Add / Edit Department");
        ft.setFont(Theme.FONT_HEADING); ft.setForeground(Theme.ACCENT_YELLOW);
        JTextField tfDeptName = UIComponents.styledField("Department Name *");
        JTextField tfDeptCode = UIComponents.styledField("Dept Code *");
        JTextField tfHOD      = UIComponents.styledField("HOD Name");

        g.gridy=0; card.add(ft,g);
        g.gridy=1; card.add(tfDeptName,g);
        g.gridy=2; card.add(tfDeptCode,g);
        g.gridy=3; card.add(tfHOD,g);

        String[] cols2 = {"ID","Name","Code","HOD","Created"};
        DefaultTableModel dModel = new DefaultTableModel(cols2,0);
        JTable dTable = UIComponents.createDarkTable(dModel);

        Runnable loadDepts2 = () -> {
            dModel.setRowCount(0);
            try(Connection con=DatabaseConnection.getConnection();Statement st=con.createStatement();
                ResultSet rs=st.executeQuery("SELECT dept_id,dept_name,dept_code,hod_name,DATE(created_at) FROM departments ORDER BY dept_name")){
                while(rs.next()) dModel.addRow(new Object[]{rs.getInt(1),rs.getString(2),rs.getString(3),rs.getString(4),rs.getString(5)});
            }catch(SQLException e){JOptionPane.showMessageDialog(null,"DB Error: "+e.getMessage());}
        };
        loadDepts2.run();

        dTable.getSelectionModel().addListSelectionListener(e -> {
            if(!e.getValueIsAdjusting()&&dTable.getSelectedRow()>=0){
                int r=dTable.getSelectedRow();
                tfDeptName.setText((String)dModel.getValueAt(r,1));
                tfDeptCode.setText((String)dModel.getValueAt(r,2));
                tfHOD.setText(dModel.getValueAt(r,3)!=null?(String)dModel.getValueAt(r,3):"");
            }
        });

        JPanel btnRow=new JPanel(new GridLayout(1,2,8,0));btnRow.setOpaque(false);
        UIComponents.RoundedButton btnSave=new UIComponents.RoundedButton("💾 Save",Theme.ACCENT_YELLOW.darker());
        UIComponents.RoundedButton btnDel=new UIComponents.RoundedButton("🗑 Delete",Theme.ACCENT_RED.darker());
        btnRow.add(btnSave);btnRow.add(btnDel);
        g.gridy=4; card.add(btnRow,g);

        btnSave.addActionListener(e->{
            String name=tfDeptName.getText().trim(),code=tfDeptCode.getText().trim();
            if(name.isEmpty()||code.isEmpty()){JOptionPane.showMessageDialog(null,"Name and Code required.");return;}
            try(Connection con=DatabaseConnection.getConnection();PreparedStatement check=con.prepareStatement("SELECT dept_id FROM departments WHERE dept_code=?")){
                check.setString(1,code);ResultSet rs=check.executeQuery();
                if(rs.next()){int id=rs.getInt(1);PreparedStatement upd=con.prepareStatement("UPDATE departments SET dept_name=?,hod_name=? WHERE dept_id=?");upd.setString(1,name);upd.setString(2,tfHOD.getText().trim());upd.setInt(3,id);upd.executeUpdate();}
                else{PreparedStatement ins=con.prepareStatement("INSERT INTO departments(dept_name,dept_code,hod_name) VALUES(?,?,?)");ins.setString(1,name);ins.setString(2,code);ins.setString(3,tfHOD.getText().trim());ins.executeUpdate();}
                JOptionPane.showMessageDialog(null,"Department saved!","OK",JOptionPane.INFORMATION_MESSAGE);
                for(JTextField t:new JTextField[]{tfDeptName,tfDeptCode,tfHOD})t.setText("");
                loadDepts2.run();
            }catch(SQLException ex){JOptionPane.showMessageDialog(null,"Error: "+ex.getMessage());}
        });

        btnDel.addActionListener(e->{
            int row=dTable.getSelectedRow();if(row<0){JOptionPane.showMessageDialog(null,"Select a row.");return;}
            int id=(int)dModel.getValueAt(row,0);
            if(JOptionPane.showConfirmDialog(null,"Delete department?","Confirm",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION)return;
            try(Connection con=DatabaseConnection.getConnection();PreparedStatement ps=con.prepareStatement("DELETE FROM departments WHERE dept_id=?")){ps.setInt(1,id);ps.executeUpdate();loadDepts2.run();}catch(SQLException ex){JOptionPane.showMessageDialog(null,"Error: "+ex.getMessage());}
        });

        outer.add(card, BorderLayout.WEST);
        outer.add(UIComponents.darkScroll(dTable), BorderLayout.CENTER);
        return outer;
    }

    private void loadDepts(JComboBox<String> cb) {
        cb.addItem("Select Dept");
        try(Connection con=DatabaseConnection.getConnection();Statement st=con.createStatement();
            ResultSet rs=st.executeQuery("SELECT dept_name FROM departments ORDER BY dept_name")){
            while(rs.next()) cb.addItem(rs.getString(1));
        }catch(SQLException ignored){}
    }

    private int getDeptId(String name, Connection con) throws SQLException {
        PreparedStatement ps=con.prepareStatement("SELECT dept_id FROM departments WHERE dept_name=?");
        ps.setString(1,name); ResultSet rs=ps.executeQuery();
        return rs.next()?rs.getInt(1):1;
    }
}
