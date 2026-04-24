package com.sgms.utils;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;

/**
 * Reusable custom-painted Swing components for a consistent dark theme.
 */
public class UIComponents {

    // ── Rounded Button ────────────────────────────────────────
    public static class RoundedButton extends JButton {
        private Color bg;
        private Color hoverBg;
        private boolean hovered = false;

        public RoundedButton(String text, Color bg) {
            super(text);
            this.bg      = bg;
            this.hoverBg = Theme.lighter(bg, 1.25f);
            setForeground(Color.WHITE);
            setFont(Theme.FONT_BUTTON);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(120, 36));

            addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) { hovered = true;  repaint(); }
                public void mouseExited (MouseEvent e) { hovered = false; repaint(); }
            });
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(hovered ? hoverBg : bg);
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 10, 10));
            super.paintComponent(g2);
            g2.dispose();
        }
    }

    // ── Styled Text Field ─────────────────────────────────────
    public static JTextField styledField(String placeholder) {
        JTextField tf = new JTextField(placeholder) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(30, 40, 75));
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 8, 8));
                super.paintComponent(g2);
                g2.dispose();
            }
        };
        tf.setOpaque(false);
        tf.setForeground(Theme.TEXT_PRIMARY);
        tf.setCaretColor(Theme.ACCENT);
        tf.setFont(Theme.FONT_BODY);
        tf.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(Theme.BORDER, 1, true),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        tf.setPreferredSize(new Dimension(180, 34));
        return tf;
    }

    // ── Styled ComboBox ───────────────────────────────────────
    public static <T> JComboBox<T> styledCombo(T[] items) {
        JComboBox<T> cb = new JComboBox<>(items);
        cb.setBackground(new Color(30, 40, 75));
        cb.setForeground(Theme.TEXT_PRIMARY);
        cb.setFont(Theme.FONT_BODY);
        cb.setBorder(new LineBorder(Theme.BORDER, 1));
        cb.setPreferredSize(new Dimension(180, 34));
        return cb;
    }

    // ── Dark Table ────────────────────────────────────────────
    public static JTable createDarkTable(DefaultTableModel model) {
        JTable table = new JTable(model) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
            @Override public Component prepareRenderer(TableCellRenderer r, int row, int col) {
                Component c = super.prepareRenderer(r, row, col);
                if (isRowSelected(row)) {
                    c.setBackground(Theme.ACCENT.darker());
                    c.setForeground(Color.WHITE);
                } else {
                    c.setBackground(row % 2 == 0 ? Theme.BG_PANEL : Theme.TABLE_ROW_ALT);
                    c.setForeground(Theme.TEXT_PRIMARY);
                }
                return c;
            }
        };
        table.setFont(Theme.FONT_BODY);
        table.setRowHeight(Theme.ROW_H);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 4));
        table.setBackground(Theme.BG_PANEL);
        table.setForeground(Theme.TEXT_PRIMARY);
        table.setSelectionBackground(Theme.ACCENT.darker());
        table.setSelectionForeground(Color.WHITE);

        JTableHeader header = table.getTableHeader();
        header.setBackground(Theme.TABLE_HEADER);
        header.setForeground(Theme.ACCENT);
        header.setFont(Theme.FONT_HEADING);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, Theme.ACCENT));
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 38));

        // Center-align all cells
        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(SwingConstants.CENTER);
        for (int i = 0; i < model.getColumnCount(); i++)
            table.getColumnModel().getColumn(i).setCellRenderer(center);

        return table;
    }

    // ── Section Label ─────────────────────────────────────────
    public static JLabel sectionLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(Theme.FONT_TITLE);
        lbl.setForeground(Theme.TEXT_PRIMARY);
        lbl.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 0));
        return lbl;
    }

    // ── Card Panel ────────────────────────────────────────────
    public static JPanel cardPanel() {
        JPanel p = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.BG_PANEL);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 14, 14));
                g2.setColor(Theme.BORDER);
                g2.draw(new RoundRectangle2D.Float(0, 0, getWidth()-1, getHeight()-1, 14, 14));
                g2.dispose();
            }
        };
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        return p;
    }

    // ── Scroll Pane ───────────────────────────────────────────
    public static JScrollPane darkScroll(Component view) {
        JScrollPane sp = new JScrollPane(view);
        sp.setBackground(Theme.BG_PANEL);
        sp.getViewport().setBackground(Theme.BG_PANEL);
        sp.setBorder(new LineBorder(Theme.BORDER, 1, true));
        sp.getVerticalScrollBar().setBackground(Theme.BG_DARK);
        sp.getHorizontalScrollBar().setBackground(Theme.BG_DARK);
        return sp;
    }
}
