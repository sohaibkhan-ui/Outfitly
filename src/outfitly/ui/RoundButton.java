package outfitly.ui;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.*;

/**
 * Pill-shaped button in several styles: filled, outlined, chip (toggle), light (for dark backgrounds)
 * and danger. Buttons are compact by default so they never look oversized.
 */
public class RoundButton extends JButton {
    private enum Mode { FILLED, OUTLINE, LIGHT, DANGER }

    private final Color base;
    private final Color outlineTextColor;
    private final Mode mode;
    private final boolean chip;
    private boolean active;
    private boolean hover;

    private RoundButton(String text, Color base, Color outlineTextColor, Mode mode, boolean chip) {
        super(text);
        this.base = base;
        this.outlineTextColor = outlineTextColor;
        this.mode = mode;
        this.chip = chip;
        this.active = mode == Mode.FILLED || mode == Mode.LIGHT;
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setFont(Theme.BOLD);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setBorder(BorderFactory.createEmptyBorder(9, 20, 9, 20));
        applyTextColor();
        addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
            @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
        });
    }

    /** Kept for compatibility with older code: filled or outlined button with a custom base colour. */
    public RoundButton(String text, Color base, Color outlineTextColor, boolean outline) {
        this(text, base, outlineTextColor, outline ? Mode.OUTLINE : Mode.FILLED, false);
    }

    public static RoundButton filled(String text) { return new RoundButton(text, Theme.ACCENT, Color.WHITE, Mode.FILLED, false); }
    public static RoundButton dark(String text) { return new RoundButton(text, Theme.PRIMARY, Color.WHITE, Mode.FILLED, false); }
    public static RoundButton outlined(String text) { return new RoundButton(text, Theme.ACCENT, Theme.TEXT, Mode.OUTLINE, false); }
    public static RoundButton danger(String text) { return new RoundButton(text, Theme.ERROR, Theme.ERROR, Mode.DANGER, false); }
    public static RoundButton light(String text) { return new RoundButton(text, Color.WHITE, Color.WHITE, Mode.LIGHT, false); }

    /** A toggle chip: white when off, ink-filled when active. */
    public static RoundButton chip(String text) {
        RoundButton b = new RoundButton(text, Theme.PRIMARY, Theme.TEXT, Mode.OUTLINE, true);
        b.setBorder(BorderFactory.createEmptyBorder(6, 16, 6, 16));
        b.setFont(Theme.ui(Font.BOLD, 13));
        return b;
    }

    /** Smaller padding and font, for use inside cards and toolbars. */
    public RoundButton compact() {
        setBorder(BorderFactory.createEmptyBorder(6, 15, 6, 15));
        setFont(Theme.ui(Font.BOLD, 13));
        return this;
    }

    public void setActive(boolean active) {
        this.active = active;
        applyTextColor();
        repaint();
    }

    private void applyTextColor() {
        if (mode == Mode.OUTLINE) setForeground(active ? Color.WHITE : outlineTextColor);
        else if (mode == Mode.DANGER) setForeground(outlineTextColor);
        else setForeground(Color.WHITE);
    }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth(), h = getHeight();
        switch (mode) {
            case FILLED:
                fill(g2, hover ? (base == Theme.ACCENT ? Theme.ACCENT_DARK : base.brighter()) : base, w, h);
                break;
            case LIGHT:
                fill(g2, new Color(255, 255, 255, hover ? 70 : 40), w, h);
                g2.setColor(new Color(255, 255, 255, 140));
                g2.drawRoundRect(0, 0, w - 1, h - 1, h, h);
                break;
            case DANGER:
                fill(g2, hover ? new Color(0xFBEAE8) : Theme.SURFACE, w - 1, h - 1);
                g2.setColor(new Color(0xE9C4C0));
                g2.drawRoundRect(0, 0, w - 1, h - 1, h, h);
                break;
            default: // OUTLINE or chip
                if (active) {
                    fill(g2, base, w, h);
                } else {
                    fill(g2, hover ? Theme.SUBTLE : Theme.SURFACE, w - 1, h - 1);
                    g2.setColor(Theme.BORDER);
                    g2.drawRoundRect(0, 0, w - 1, h - 1, h, h);
                }
        }
        g2.dispose();
        super.paintComponent(g);
    }

    private void fill(Graphics2D g2, Color c, int w, int h) {
        g2.setColor(c);
        g2.fillRoundRect(0, 0, w, h, h, h);
    }
}
