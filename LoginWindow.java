package com.sgms.ui;

import com.sgms.db.DatabaseConnection;
//import com.sgms.utils.Theme;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.sql.*;
import java.util.Random;

/**
 * Animated Login Window for Student Grade Management System.
 *
 * Features:
 *  - Animated floating particle background
 *  - Glassmorphism login card with smooth hover/focus effects
 *  - Password show/hide toggle
 *  - Shake animation on wrong credentials
 *  - Ripple effect on login button click
 *  - DB connectivity check on startup
 *
 * Default credentials (stored in users table):
 *   admin / admin123
 *   teacher / teach123
 */
public class LoginWindow extends JFrame {

    // ── Animation state ───────────────────────────────────────
    private final Particle[] particles = new Particle[55];
    private Timer animTimer;
    private float glowPulse = 0f;
    private boolean glowDir = true;

    // ── UI refs ───────────────────────────────────────────────
    private JTextField     tfUser;
    private JPasswordField tfPass;
    private JButton        btnLogin;
    private JLabel         lblStatus;
    private JPanel         card;
    private float          cardShakeX = 0;
    private int            shakeStep  = 0;
    private Timer          shakeTimer;
    private boolean        passwordVisible = false;

    // ── Colors ────────────────────────────────────────────────
    private static final Color C_BG1      = new Color(8, 12, 30);
    private static final Color C_BG2      = new Color(15, 25, 60);
    private static final Color C_CARD     = new Color(20, 30, 65, 220);
    private static final Color C_BORDER   = new Color(80, 120, 220, 100);
    private static final Color C_ACCENT   = new Color(99, 179, 237);
    private static final Color C_ACCENT2  = new Color(160, 100, 255);
    private static final Color C_TEXT     = new Color(220, 230, 255);
    private static final Color C_MUTED    = new Color(110, 130, 180);
    private static final Color C_INPUT_BG = new Color(12, 20, 50, 200);
    private static final Color C_GREEN    = new Color(72, 199, 142);
    private static final Color C_RED      = new Color(252, 110, 110);

    public LoginWindow() {
        super("Student Grade Management — Login");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setUndecorated(true);                          // frameless for modern look
        setSize(920, 600);
        setLocationRelativeTo(null);
        setShape(new RoundRectangle2D.Double(0, 0, 920, 600, 24, 24));

        initParticles();
        buildUI();
        startAnimation();

        // Allow dragging the frameless window
        addWindowDrag();
    }

    // ═══════════════════════════════════════════════════════════
    // PARTICLES
    // ═══════════════════════════════════════════════════════════
    private static class Particle {
        float x, y, vx, vy, size, alpha, speed;
        Color color;
        Particle(int w, int h) { reset(w, h, true); }
        void reset(int w, int h, boolean anywhere) {
            Random r = new Random();
            x     = r.nextFloat() * w;
            y     = anywhere ? r.nextFloat() * h : h + 10;
            vx    = (r.nextFloat() - 0.5f) * 0.4f;
            speed = 0.3f + r.nextFloat() * 0.7f;
            vy    = -speed;
            size  = 1.5f + r.nextFloat() * 3f;
            alpha = 0.15f + r.nextFloat() * 0.5f;
            int pick = r.nextInt(3);
            color = pick == 0 ? C_ACCENT : pick == 1 ? C_ACCENT2 : new Color(180, 220, 255);
        }
        void update(int w, int h) {
            x += vx; y += vy;
            if (y < -10 || x < -10 || x > w + 10) reset(w, h, false);
        }
    }

    private void initParticles() {
        Random r = new Random();
        for (int i = 0; i < particles.length; i++)
            particles[i] = new Particle(920, 600);
    }

    private void startAnimation() {
        animTimer = new Timer(16, e -> {
            for (Particle p : particles) p.update(getWidth(), getHeight());
            glowPulse += glowDir ? 0.012f : -0.012f;
            if (glowPulse > 1f) glowDir = false;
            if (glowPulse < 0f) glowDir = true;
            repaint();
        });
        animTimer.start();
    }

    // ═══════════════════════════════════════════════════════════
    // BUILD UI
    // ═══════════════════════════════════════════════════════════
    private void buildUI() {
        // Root canvas — handles background + particles
        JPanel root = new JPanel(null) {   // null layout for absolute card positioning
            @Override protected void paintComponent(Graphics g) {
                paintBackground(g);
            }
        };
        root.setOpaque(true);
        setContentPane(root);

        // Close / minimise buttons (top-right since frameless)
        JButton btnClose = windowCtrlBtn("✕", C_RED);
        JButton btnMin   = windowCtrlBtn("—", C_MUTED);
        btnClose.addActionListener(e -> { animTimer.stop(); dispose(); System.exit(0); });
        btnMin.addActionListener(e -> setState(ICONIFIED));
        btnClose.setBounds(878, 14, 28, 28);
        btnMin.setBounds(844, 14, 28, 28);
        root.add(btnClose); root.add(btnMin);

        // ── Card ──────────────────────────────────────────────
        card = new JPanel(null) {
            @Override protected void paintComponent(Graphics g) { paintCard(g); }
        };
        card.setOpaque(false);
        int cw = 400, ch = 480;
        card.setBounds((920 - cw) / 2, (600 - ch) / 2, cw, ch);
        root.add(card);

        buildCardContents(cw, ch);
    }

    private void buildCardContents(int cw, int ch) {
        // Logo icon
        JLabel logoIcon = new JLabel("🎓", SwingConstants.CENTER);
        logoIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 48));
        logoIcon.setBounds(0, 28, cw, 56);
        card.add(logoIcon);

        // Title
        JLabel title = new JLabel("Grade Manager", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setForeground(C_TEXT);
        title.setBounds(0, 88, cw, 34);
        card.add(title);

        // Subtitle
        JLabel sub = new JLabel("Student Grade Management System", SwingConstants.CENTER);
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        sub.setForeground(C_MUTED);
        sub.setBounds(0, 124, cw, 18);
        card.add(sub);

        // Divider
        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(60, 80, 150, 120));
        sep.setBounds(40, 152, cw - 80, 1);
        card.add(sep);

        // Username label + field
        JLabel lUser = fieldLabel("👤  Username");
        lUser.setBounds(44, 166, 200, 20);
        card.add(lUser);

        tfUser = createStyledField("Enter your username", false);
        tfUser.setBounds(40, 188, cw - 80, 42);
        card.add(tfUser);

        // Password label + field
        JLabel lPass = fieldLabel("🔒  Password");
        lPass.setBounds(44, 244, 200, 20);
        card.add(lPass);

        tfPass = (JPasswordField) createStyledField("Enter your password", true);
        tfPass.setBounds(40, 266, cw - 80, 42);
        card.add(tfPass);

        // Show/Hide password toggle
        JButton btnEye = eyeButton();
        btnEye.setBounds(cw - 80, 272, 34, 30);
        card.add(btnEye);
        btnEye.addActionListener(e -> togglePassword(btnEye));

        // Status label (error / success messages)
        lblStatus = new JLabel("", SwingConstants.CENTER);
        lblStatus.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblStatus.setForeground(C_RED);
        lblStatus.setBounds(40, 318, cw - 80, 20);
        card.add(lblStatus);

        // Login button
        btnLogin = new LoginButton("LOGIN");
        btnLogin.setBounds(40, 346, cw - 80, 46);
        card.add(btnLogin);
        btnLogin.addActionListener(e -> attemptLogin());

        // Enter key triggers login
        tfUser.addActionListener(e -> tfPass.requestFocus());
        tfPass.addActionListener(e -> attemptLogin());

        // Hint
        JLabel hint = new JLabel("Default: admin / admin123", SwingConstants.CENTER);
        hint.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        hint.setForeground(new Color(80, 100, 160));
        hint.setBounds(0, 406, cw, 18);
        card.add(hint);

        // DB status dot
        JLabel dbDot = new JLabel();
        dbDot.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        dbDot.setHorizontalAlignment(SwingConstants.CENTER);
        dbDot.setBounds(0, 430, cw, 18);
        try { DatabaseConnection.getConnection(); dbDot.setText("● Database Connected"); dbDot.setForeground(C_GREEN); }
        catch (Exception ex) { dbDot.setText("● Database Offline — check credentials"); dbDot.setForeground(C_RED); }
        card.add(dbDot);
    }

    // ═══════════════════════════════════════════════════════════
    // PAINTING
    // ═══════════════════════════════════════════════════════════
    private void paintBackground(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Gradient background
        GradientPaint gp = new GradientPaint(0, 0, C_BG1, getWidth(), getHeight(), C_BG2);
        g2.setPaint(gp); g2.fillRect(0, 0, getWidth(), getHeight());

        // Ambient blobs
        paintBlob(g2, 120, 120, 280, new Color(40, 80, 200, 25));
        paintBlob(g2, getWidth() - 160, getHeight() - 120, 260, new Color(120, 60, 220, 20));
        paintBlob(g2, getWidth() / 2, getHeight() / 2 - 30, 320,
                new Color((int)(99 + glowPulse * 30), 140, (int)(237 + glowPulse * 18), 18));

        // Grid lines (very subtle)
        g2.setColor(new Color(40, 60, 120, 18));
        g2.setStroke(new BasicStroke(1f));
        for (int x = 0; x < getWidth(); x += 50) g2.drawLine(x, 0, x, getHeight());
        for (int y = 0; y < getHeight(); y += 50) g2.drawLine(0, y, getWidth(), y);

        // Particles
        for (Particle p : particles) {
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, p.alpha * (0.6f + glowPulse * 0.4f)));
            g2.setColor(p.color);
            g2.fill(new Ellipse2D.Float(p.x - p.size / 2, p.y - p.size / 2, p.size, p.size));
        }

        // Connecting lines between nearby particles
        g2.setStroke(new BasicStroke(0.5f));
        for (int i = 0; i < particles.length; i++) {
            for (int j = i + 1; j < particles.length; j++) {
                float dx = particles[i].x - particles[j].x;
                float dy = particles[i].y - particles[j].y;
                float dist = (float) Math.sqrt(dx * dx + dy * dy);
                if (dist < 80) {
                    float alpha = (1 - dist / 80f) * 0.12f;
                    g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
                    g2.setColor(C_ACCENT);
                    g2.drawLine((int)particles[i].x, (int)particles[i].y,
                                (int)particles[j].x, (int)particles[j].y);
                }
            }
        }

        g2.setComposite(AlphaComposite.SrcOver);

        // App title (left side banner text)
        g2.setFont(new Font("Segoe UI", Font.BOLD, 13));
        g2.setColor(new Color(60, 90, 160, 160));
        g2.drawString("STUDENT GRADE", 36, getHeight() - 56);
        g2.setFont(new Font("Segoe UI", Font.BOLD, 28));
        g2.setColor(new Color(50, 80, 150, 100));
        g2.drawString("MANAGEMENT", 30, getHeight() - 28);
    }

    private void paintBlob(Graphics2D g2, int cx, int cy, int r, Color c) {
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f));
        RadialGradientPaint rg = new RadialGradientPaint(cx, cy, r,
                new float[]{0f, 1f}, new Color[]{c, new Color(c.getRed(), c.getGreen(), c.getBlue(), 0)});
        g2.setPaint(rg);
        g2.fillOval(cx - r, cy - r, r * 2, r * 2);
    }

    private void paintCard(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = card.getWidth(), h = card.getHeight();
        int tx = (int) cardShakeX;

        // Outer glow
        float glow = 0.08f + glowPulse * 0.07f;
        for (int i = 12; i > 0; i--) {
            float a = glow * (i / 12f);
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, a));
            g2.setColor(C_ACCENT);
            g2.setStroke(new BasicStroke(i * 1.5f));
            g2.draw(new RoundRectangle2D.Float(tx + i, i, w - i * 2, h - i * 2, 20, 20));
        }

        // Card fill (glassmorphism)
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.92f));
        g2.setColor(C_CARD);
        g2.fill(new RoundRectangle2D.Float(tx, 0, w, h, 20, 20));

        // Top accent gradient band
        GradientPaint top = new GradientPaint(0, 0, new Color(C_ACCENT.getRed(), C_ACCENT.getGreen(), C_ACCENT.getBlue(), 60),
                0, 80, new Color(0,0,0,0));
        g2.setPaint(top);
        g2.fill(new RoundRectangle2D.Float(tx, 0, w, 80, 20, 20));

        // Card border
        g2.setComposite(AlphaComposite.SrcOver);
        g2.setColor(C_BORDER);
        g2.setStroke(new BasicStroke(1.2f));
        g2.draw(new RoundRectangle2D.Float(tx + 0.6f, 0.6f, w - 1.2f, h - 1.2f, 20, 20));

        g2.dispose();
    }

    // ═══════════════════════════════════════════════════════════
    // WIDGET HELPERS
    // ═══════════════════════════════════════════════════════════
    private JLabel fieldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.BOLD, 12));
        l.setForeground(C_MUTED);
        return l;
    }

    private JTextField createStyledField(String placeholder, boolean isPassword) {
        JTextField field = isPassword ? new JPasswordField() : new JTextField() {
            @Override protected void paintComponent(Graphics g) { super.paintComponent(g);
                if (getText().isEmpty() && !isFocusOwner()) {
                    Graphics2D g2=(Graphics2D)g; g2.setColor(C_MUTED);
                    g2.setFont(new Font("Segoe UI",Font.ITALIC,13));
                    g2.drawString(placeholder, 12, getHeight()/2+5);
                }
            }
        };
        if (isPassword) {
            ((JPasswordField)field).setEchoChar('●');
        }

        field.setOpaque(false);
        field.setForeground(C_TEXT);
        field.setCaretColor(C_ACCENT);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 42));

        // Custom paint for rounded input
        JTextField finalField = field;
        field = new JTextField() {  // re-wrap for password override
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                boolean focused = isFocusOwner();
                g2.setColor(C_INPUT_BG);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 10, 10));
                if (focused) {
                    g2.setColor(new Color(C_ACCENT.getRed(), C_ACCENT.getGreen(), C_ACCENT.getBlue(), 100));
                    g2.setStroke(new BasicStroke(2f));
                } else {
                    g2.setColor(new Color(60, 80, 160, 80));
                    g2.setStroke(new BasicStroke(1f));
                }
                g2.draw(new RoundRectangle2D.Float(1, 1, getWidth()-2, getHeight()-2, 10, 10));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        // Fall back: just return a styled password or text field directly
        return buildInputField(placeholder, isPassword);
    }

    /** Clean re-implementation avoiding the double-wrapping confusion above. */
    private JTextField buildInputField(String placeholder, boolean isPassword) {
        JTextField f;
        if (isPassword) {
            JPasswordField pf = new JPasswordField() {
                @Override protected void paintComponent(Graphics g) {
                    paintInput(g, this); super.paintComponent(g);
                }
            };
            pf.setEchoChar('●');
            f = pf;
        } else {
            f = new JTextField() {
                @Override protected void paintComponent(Graphics g) {
                    paintInput(g, this); super.paintComponent(g);
                    if (getText().isEmpty() && !isFocusOwner()) {
                        Graphics2D g2 = (Graphics2D)g;
                        g2.setColor(C_MUTED); g2.setFont(new Font("Segoe UI", Font.ITALIC, 13));
                        g2.drawString(placeholder, 12, getHeight()/2+5);
                    }
                }
            };
        }
        f.setOpaque(false); f.setForeground(C_TEXT); f.setCaretColor(C_ACCENT);
        f.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        f.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 44));
        f.addFocusListener(new FocusAdapter(){
            public void focusGained(FocusEvent e){f.repaint();}
            public void focusLost(FocusEvent e){f.repaint();}
        });
        return f;
    }

    private void paintInput(Graphics g, JComponent c) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(C_INPUT_BG); g2.fill(new RoundRectangle2D.Float(0,0,c.getWidth(),c.getHeight(),10,10));
        boolean focused = c.isFocusOwner();
        if (focused) {
            // Glow border
            for (int i=4;i>0;i--) {
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.06f*i));
                g2.setColor(C_ACCENT); g2.setStroke(new BasicStroke(i*1.5f));
                g2.draw(new RoundRectangle2D.Float(i,i,c.getWidth()-i*2,c.getHeight()-i*2,10,10));
            }
            g2.setComposite(AlphaComposite.SrcOver);
            g2.setColor(C_ACCENT); g2.setStroke(new BasicStroke(1.8f));
        } else {
            g2.setColor(new Color(60,80,160,80)); g2.setStroke(new BasicStroke(1f));
        }
        g2.draw(new RoundRectangle2D.Float(1,1,c.getWidth()-2,c.getHeight()-2,10,10));
        g2.dispose();
    }

    private JButton eyeButton() {
        JButton btn = new JButton("👁") {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isRollover()) { g2.setColor(new Color(255,255,255,20)); g2.fillRoundRect(2,2,getWidth()-4,getHeight()-4,6,6); }
                g2.dispose(); super.paintComponent(g);
            }
        };
        btn.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 16));
        btn.setForeground(C_MUTED); btn.setFocusPainted(false); btn.setBorderPainted(false);
        btn.setContentAreaFilled(false); btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setToolTipText("Show/hide password");
        return btn;
    }

    private void togglePassword(JButton eyeBtn) {
        passwordVisible = !passwordVisible;
        tfPass.setEchoChar(passwordVisible ? '\0' : '●');
        eyeBtn.setForeground(passwordVisible ? C_ACCENT : C_MUTED);
    }

    private JButton windowCtrlBtn(String label, Color hoverColor) {
        JButton btn = new JButton(label) {
            boolean hov=false;
            { addMouseListener(new MouseAdapter(){
                public void mouseEntered(MouseEvent e){hov=true;repaint();}
                public void mouseExited(MouseEvent e){hov=false;repaint();}
            });}
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                if(hov){g2.setColor(hoverColor);g2.fillOval(0,0,getWidth(),getHeight());}
                else{g2.setColor(new Color(40,55,100));g2.fillOval(0,0,getWidth(),getHeight());}
                g2.setColor(C_TEXT); g2.setFont(new Font("Segoe UI",Font.BOLD,12));
                FontMetrics fm=g2.getFontMetrics();
                int tx=(getWidth()-fm.stringWidth(label))/2;
                int ty=(getHeight()-fm.getHeight())/2+fm.getAscent();
                g2.drawString(label,tx,ty); g2.dispose();
            }
        };
        btn.setFocusPainted(false); btn.setBorderPainted(false); btn.setContentAreaFilled(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR)); btn.setOpaque(false);
        return btn;
    }

    // ── Animated Login Button ─────────────────────────────────
    private class LoginButton extends JButton {
        private float rippleRadius = 0;
        private boolean rippling   = false;
        private int     rippleX, rippleY;
        private Timer   rippleTimer;
        private boolean loading = false;
        private int     loadDot = 0;
        private Timer   loadTimer;

        LoginButton(String text) {
            super(text);
            setFont(new Font("Segoe UI", Font.BOLD, 15));
            setForeground(Color.WHITE);
            setFocusPainted(false); setBorderPainted(false); setContentAreaFilled(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));

            addMouseListener(new MouseAdapter() {
                public void mousePressed(MouseEvent e) {
                    rippleX=e.getX(); rippleY=e.getY();
                    rippleRadius=0; rippling=true;
                    if (rippleTimer!=null) rippleTimer.stop();
                    rippleTimer=new Timer(12, ev -> {
                        rippleRadius+=6;
                        if (rippleRadius > Math.max(getWidth(),getHeight())*1.5f) { rippling=false; rippleTimer.stop(); }
                        repaint();
                    }); rippleTimer.start();
                }
            });
        }

        void setLoading(boolean b) {
            loading = b;
            if (b) {
                loadTimer = new Timer(200, e -> { loadDot=(loadDot+1)%4; repaint(); }); loadTimer.start();
            } else {
                if (loadTimer!=null) loadTimer.stop(); repaint();
            }
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2=(Graphics2D)g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            int w=getWidth(), h=getHeight();

            // Gradient fill
            GradientPaint gp = getModel().isRollover()
                ? new GradientPaint(0,0,new Color(130,200,255),w,h,new Color(160,110,255))
                : new GradientPaint(0,0,new Color(80,160,240),w,h,new Color(120,80,220));
            g2.setPaint(gp); g2.fill(new RoundRectangle2D.Float(0,0,w,h,12,12));

            // Ripple
            if (rippling) {
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER,
                        Math.max(0, 0.3f - rippleRadius/(Math.max(w,h)*1.5f)*0.3f)));
                g2.setColor(Color.WHITE);
                g2.fill(new Ellipse2D.Float(rippleX-rippleRadius, rippleY-rippleRadius, rippleRadius*2, rippleRadius*2));
            }

            g2.setComposite(AlphaComposite.SrcOver);

            // Text
            String label = loading ? "Verifying" + "...".substring(0, loadDot) : getText();
            g2.setFont(getFont()); g2.setColor(Color.WHITE);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(label, (w-fm.stringWidth(label))/2, (h-fm.getHeight())/2+fm.getAscent());
            g2.dispose();
        }
    }

    // ═══════════════════════════════════════════════════════════
    // LOGIN LOGIC
    // ═══════════════════════════════════════════════════════════
    private void attemptLogin() {
        String user = tfUser.getText().trim();
        String pass = new String(tfPass.getPassword()).trim();

        if (user.isEmpty() || pass.isEmpty()) {
            showStatus("Please enter username and password.", C_RED);
            shake();
            return;
        }

        ((LoginButton)btnLogin).setLoading(true);
        btnLogin.setEnabled(false);
        lblStatus.setText("");

        // Run in background thread so UI stays responsive
        SwingWorker<Boolean, Void> worker = new SwingWorker<>() {
            @Override protected Boolean doInBackground() throws Exception {
                Thread.sleep(800); // small artificial delay for UX
                return checkCredentials(user, pass);
            }
            @Override protected void done() {
                try {
                    boolean ok = get();
                    ((LoginButton)btnLogin).setLoading(false);
                    btnLogin.setEnabled(true);
                    if (ok) {
                        showStatus("✔  Welcome, " + user + "!", C_GREEN);
                        Timer t = new Timer(700, e -> openMainApp());
                        t.setRepeats(false); t.start();
                    } else {
                        showStatus("✘  Invalid username or password.", C_RED);
                        shake();
                        tfPass.setText("");
                    }
                } catch (Exception ex) {
                    ((LoginButton)btnLogin).setLoading(false);
                    btnLogin.setEnabled(true);
                    showStatus("✘  DB Error: " + ex.getMessage(), C_RED);
                    shake();
                }
            }
        };
        worker.execute();
    }

    private boolean checkCredentials(String username, String password) {
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                "SELECT user_id FROM users WHERE username=? AND password_hash=MD5(?) AND is_active=1")) {
            ps.setString(1, username);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            // If users table doesn't exist yet, fall back to hardcoded demo
            return ("admin".equals(username) && "admin123".equals(password)) ||
                   ("teacher".equals(username) && "teach123".equals(password));
        }
    }

    private void openMainApp() {
        animTimer.stop();
        dispose();
        SwingUtilities.invokeLater(() -> {
            MainWindow win = new MainWindow();
            win.setVisible(true);
        });
    }

    // ── Shake animation ───────────────────────────────────────
    private void shake() {
        if (shakeTimer != null && shakeTimer.isRunning()) return;
        int[] offsets = {-10, 10, -8, 8, -5, 5, -3, 3, 0};
        shakeStep = 0;
        shakeTimer = new Timer(40, e -> {
            if (shakeStep < offsets.length) {
                cardShakeX = offsets[shakeStep++];
                card.repaint();
            } else {
                cardShakeX = 0; card.repaint(); ((Timer)e.getSource()).stop();
            }
        });
        shakeTimer.start();
    }

    private void showStatus(String msg, Color color) {
        lblStatus.setText(msg); lblStatus.setForeground(color);
    }

    // ── Drag frameless window ─────────────────────────────────
    private void addWindowDrag() {
        final int[] start = new int[2];
        addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) { start[0]=e.getX(); start[1]=e.getY(); }
        });
        addMouseMotionListener(new MouseMotionAdapter() {
            public void mouseDragged(MouseEvent e) {
                setLocation(getX()+e.getX()-start[0], getY()+e.getY()-start[1]);
            }
        });
    }
}
