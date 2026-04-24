package com.sgms.utils;

import java.awt.*;

/**
 * Central theme constants — change here to restyle the whole app.
 */
public class Theme {

    // ── Palette ──────────────────────────────────────────────
    public static final Color BG_DARK       = new Color(13,  17,  35);   // deep navy
    public static final Color BG_PANEL      = new Color(22,  29,  58);   // card bg
    public static final Color BG_SIDEBAR    = new Color(17,  22,  46);   // sidebar
    public static final Color ACCENT        = new Color(99, 179, 237);   // sky blue
    public static final Color ACCENT_HOVER  = new Color(144, 205, 244);
    public static final Color ACCENT_GREEN  = new Color(72,  199, 142);
    public static final Color ACCENT_RED    = new Color(252, 110, 110);
    public static final Color ACCENT_YELLOW = new Color(253, 203,  88);
    public static final Color TEXT_PRIMARY  = new Color(235, 240, 255);
    public static final Color TEXT_MUTED    = new Color(130, 145, 180);
    public static final Color BORDER        = new Color(40,  52,  90);
    public static final Color TABLE_HEADER  = new Color(30,  42,  82);
    public static final Color TABLE_ROW_ALT = new Color(25,  34,  68);

    // ── Typography ───────────────────────────────────────────
    public static final Font FONT_TITLE   = new Font("Segoe UI", Font.BOLD,  22);
    public static final Font FONT_HEADING = new Font("Segoe UI", Font.BOLD,  15);
    public static final Font FONT_BODY    = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_SMALL   = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FONT_BUTTON  = new Font("Segoe UI", Font.BOLD,  13);

    // ── Sizes ────────────────────────────────────────────────
    public static final int SIDEBAR_W = 220;
    public static final int ROW_H     = 32;

    // ── Helpers ──────────────────────────────────────────────
    /** Derive a slightly lighter version of a colour (for hover). */
    public static Color lighter(Color c, float factor) {
        float[] hsb = Color.RGBtoHSB(c.getRed(), c.getGreen(), c.getBlue(), null);
        hsb[2] = Math.min(1f, hsb[2] * factor);
        return Color.getHSBColor(hsb[0], hsb[1], hsb[2]);
    }
}
