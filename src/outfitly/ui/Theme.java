package outfitly.ui;

import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.font.TextAttribute;
import java.awt.geom.Path2D;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import javax.swing.*;
import javax.swing.border.AbstractBorder;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.plaf.basic.ComboPopup;
import javax.swing.text.JTextComponent;

/** Colours, fonts and small factory methods so every screen looks consistent. */
public final class Theme {
    private Theme() {}

    // ---------- palette ----------
    public static final Color BG = new Color(0xF8F5F0);          // warm ivory page background
    public static final Color SURFACE = Color.WHITE;             // cards
    public static final Color PRIMARY = new Color(0x1E1B26);     // ink (sidebar, dark buttons)
    public static final Color ACCENT = new Color(0xC4573A);      // terracotta
    public static final Color ACCENT_DARK = new Color(0xA94530);
    public static final Color ACCENT_TINT = new Color(0xF8E8E1);
    public static final Color TEXT = new Color(0x1F1D26);
    public static final Color MUTED = new Color(0x7C776F);
    public static final Color HINT = new Color(0xB3ADA3);
    public static final Color BORDER = new Color(0xE8E2D9);
    public static final Color SUBTLE = new Color(0xF2EEE7);      // chip / photo backdrop
    public static final Color ERROR = new Color(0xB83A2E);

    // ---------- fonts ----------
    private static final String UI_FAMILY = pick("Segoe UI", "SF Pro Text", "Helvetica Neue", "Inter", Font.SANS_SERIF);
    private static final String DISPLAY_FAMILY = pick("Georgia", "Playfair Display", "Cambria", "Gelasio", Font.SERIF);

    public static final Font TITLE = new Font(DISPLAY_FAMILY, Font.BOLD, 30);
    public static final Font H2 = new Font(UI_FAMILY, Font.BOLD, 18);
    public static final Font BODY = new Font(UI_FAMILY, Font.PLAIN, 14);
    public static final Font BOLD = new Font(UI_FAMILY, Font.BOLD, 14);
    public static final Font SMALL = new Font(UI_FAMILY, Font.PLAIN, 12);
    public static final Font SMALL_BOLD = new Font(UI_FAMILY, Font.BOLD, 12);

    private static String pick(String... names) {
        Set<String> have = new HashSet<>(Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
        for (String n : names) if (have.contains(n)) return n;
        return names[names.length - 1];
    }

    /** Editorial serif used for page titles and big numbers. */
    public static Font display(int size) { return new Font(DISPLAY_FAMILY, Font.BOLD, size); }
    public static Font ui(int style, int size) { return new Font(UI_FAMILY, style, size); }

    public static void install() {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) { }
        javax.imageio.ImageIO.setUseCache(false);
        UIManager.put("ToolTip.font", SMALL);
        UIManager.put("ToolTip.background", PRIMARY);
        UIManager.put("ToolTip.foreground", Color.WHITE);
        UIManager.put("ToolTip.border", BorderFactory.createEmptyBorder(4, 8, 4, 8));
    }

    // ---------- labels ----------
    public static JLabel label(String text, Font font, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(font);
        l.setForeground(color);
        return l;
    }

    /** Small upper-case caption with letter spacing, used above titles. */
    public static JLabel eyebrow(String text, Color color) {
        Map<TextAttribute, Object> attrs = new HashMap<>();
        attrs.put(TextAttribute.TRACKING, 0.14);
        JLabel l = label(text.toUpperCase(), ui(Font.BOLD, 11).deriveFont(attrs), color);
        return l;
    }

    /** Small rounded tag such as the occasion of an outfit. */
    public static JComponent pill(String text, Color background, Color foreground) {
        RoundPanel p = new RoundPanel(16, background, null);
        p.setLayout(new BorderLayout());
        p.setBorder(BorderFactory.createEmptyBorder(3, 10, 3, 10));
        p.add(label(text, SMALL_BOLD, foreground), BorderLayout.CENTER);
        p.setMaximumSize(p.getPreferredSize()); // a tag is only as wide as its text
        return p;
    }

    // ---------- inputs ----------
    public static JTextField field() { return field(null); }

    public static JTextField field(String hint) {
        JTextField f = new HintField(hint);
        styleField(f);
        return f;
    }

    public static JPasswordField password() { return password(null); }

    public static JPasswordField password(String hint) { return password(hint, 0); }

    /** rightPadding leaves room inside the field for the show/hide button. */
    public static JPasswordField password(String hint, int rightPadding) {
        JPasswordField f = new HintPassword(hint);
        styleField(f, rightPadding);
        return f;
    }

    private static void styleField(JTextComponent f) { styleField(f, 0); }

    private static void styleField(JTextComponent f, int rightPadding) {
        f.setFont(BODY);
        f.setForeground(TEXT);
        f.setCaretColor(ACCENT);
        f.setSelectionColor(ACCENT_TINT);
        f.setSelectedTextColor(TEXT);
        f.setOpaque(false);
        RoundBorder rb = new RoundBorder(BORDER, 14);
        f.setBorder(BorderFactory.createCompoundBorder(rb, BorderFactory.createEmptyBorder(10, 14, 10, 14 + rightPadding)));
        f.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { rb.setColor(ACCENT); f.repaint(); }
            @Override public void focusLost(FocusEvent e) { rb.setColor(BORDER); f.repaint(); }
        });
        fullWidth(f);
    }

    private static void paintFieldBackground(Graphics g, JComponent c) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(Color.WHITE);
        g2.fillRoundRect(0, 0, c.getWidth() - 1, c.getHeight() - 1, 14, 14);
        g2.dispose();
    }

    private static void paintHint(Graphics g, JTextComponent c, String hint, boolean empty) {
        if (!empty || hint == null) return;
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setColor(HINT);
        g2.setFont(c.getFont());
        Insets in = c.getInsets();
        FontMetrics fm = g2.getFontMetrics();
        int y = in.top + (c.getHeight() - in.top - in.bottom - fm.getHeight()) / 2 + fm.getAscent();
        g2.drawString(hint, in.left, y);
        g2.dispose();
    }

    private static final class HintField extends JTextField {
        private final String hint;
        HintField(String hint) { this.hint = hint; }
        @Override protected void paintComponent(Graphics g) {
            paintFieldBackground(g, this);
            super.paintComponent(g);
            paintHint(g, this, hint, getText().isEmpty());
        }
    }

    private static final class HintPassword extends JPasswordField {
        private final String hint;
        HintPassword(String hint) { this.hint = hint; }
        @Override protected void paintComponent(Graphics g) {
            paintFieldBackground(g, this);
            super.paintComponent(g);
            paintHint(g, this, hint, getPassword().length == 0);
        }
    }

    // ---------- combo boxes ----------
    public static JComboBox<String> combo(String[] values) {
        return styleCombo(new JComboBox<>(values), null);
    }

    /** A combo whose first entry is a grey prompt, so nothing is pre-selected. Use chosen() to read it. */
    public static JComboBox<String> placeholderCombo(String placeholder, String[] values) {
        String[] all = new String[values.length + 1];
        all[0] = placeholder;
        System.arraycopy(values, 0, all, 1, values.length);
        return styleCombo(new JComboBox<>(all), placeholder);
    }

    /** The selected value, or null while the placeholder is still showing. */
    public static String chosen(JComboBox<String> c) {
        return c.getSelectedIndex() <= 0 ? null : (String) c.getSelectedItem();
    }

    public static <T> JComboBox<T> styleCombo(JComboBox<T> c, String placeholder) {
        c.setUI(new ModernComboUI());
        c.setOpaque(false);
        c.setFont(BODY);
        c.setForeground(TEXT);
        c.setRenderer(new ComboRenderer(placeholder));
        c.setBorder(new RoundBorder(BORDER, 14));
        c.setPreferredSize(new Dimension(150, 42));
        c.setMaximumRowCount(8);
        fullWidth(c);
        return c;
    }

    private static final class ComboRenderer extends DefaultListCellRenderer {
        private final String placeholder;
        ComboRenderer(String placeholder) { this.placeholder = placeholder; }
        @Override public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                                boolean selected, boolean focus) {
            JLabel l = (JLabel) super.getListCellRendererComponent(list, value, index, selected, false);
            l.setFont(BODY);
            l.setBorder(BorderFactory.createEmptyBorder(9, 14, 9, 10));
            boolean isPlaceholder = placeholder != null && placeholder.equals(value);
            l.setForeground(isPlaceholder ? HINT : TEXT);
            if (index == -1) {
                l.setOpaque(false);
            } else {
                l.setOpaque(true);
                l.setBackground(selected ? ACCENT_TINT : Color.WHITE);
            }
            return l;
        }
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static final class ModernComboUI extends BasicComboBoxUI {
        @Override protected JButton createArrowButton() {
            JButton b = new JButton() {
                @Override protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(MUTED);
                    g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    int cx = getWidth() / 2, cy = getHeight() / 2;
                    Path2D p = new Path2D.Double();
                    p.moveTo(cx - 4, cy - 2);
                    p.lineTo(cx, cy + 2);
                    p.lineTo(cx + 4, cy - 2);
                    g2.draw(p);
                    g2.dispose();
                }
            };
            b.setBorder(BorderFactory.createEmptyBorder());
            b.setContentAreaFilled(false);
            b.setFocusPainted(false);
            b.setOpaque(false);
            return b;
        }

        @Override public void paint(Graphics g, JComponent c) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Color.WHITE);
            g2.fillRoundRect(0, 0, c.getWidth() - 1, c.getHeight() - 1, 14, 14);
            g2.dispose();
            super.paint(g, c);
        }

        @Override public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) { }

        @Override public void paintCurrentValue(Graphics g, Rectangle bounds, boolean hasFocus) {
            ListCellRenderer r = comboBox.getRenderer();
            Component c = r.getListCellRendererComponent(listBox, comboBox.getSelectedItem(), -1, false, false);
            c.setFont(comboBox.getFont());
            currentValuePane.paintComponent(g, c, comboBox, bounds.x, bounds.y, bounds.width, bounds.height, false);
        }

        @Override protected ComboPopup createPopup() {
            ComboPopup p = super.createPopup();
            if (p instanceof JComponent) ((JComponent) p).setBorder(BorderFactory.createLineBorder(BORDER));
            return p;
        }
    }

    // ---------- scroll panes ----------
    /** Thin rounded scrollbar, transparent background, no arrow buttons. */
    public static JScrollPane styleScroll(JScrollPane sp) {
        sp.setBorder(null);
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        sp.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        sp.getVerticalScrollBar().setUI(new SlimScrollBarUI());
        sp.getVerticalScrollBar().setPreferredSize(new Dimension(10, 0));
        sp.getVerticalScrollBar().setOpaque(false);
        sp.getVerticalScrollBar().setUnitIncrement(24);
        return sp;
    }

    private static final class SlimScrollBarUI extends BasicScrollBarUI {
        @Override protected JButton createDecreaseButton(int o) { return zero(); }
        @Override protected JButton createIncreaseButton(int o) { return zero(); }
        private JButton zero() {
            JButton b = new JButton();
            Dimension d = new Dimension(0, 0);
            b.setPreferredSize(d);
            b.setMinimumSize(d);
            b.setMaximumSize(d);
            return b;
        }
        @Override protected void paintTrack(Graphics g, JComponent c, Rectangle r) { }
        @Override protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
            if (r.isEmpty()) return;
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(0xD3CCC0));
            g2.fillRoundRect(r.x + 2, r.y + 2, r.width - 4, r.height - 4, 8, 8);
            g2.dispose();
        }
    }

    // ---------- layout helpers ----------
    /** Lets a component stretch sideways but never taller than it needs to be. */
    public static void fullWidth(JComponent c) {
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        c.setMaximumSize(new Dimension(Integer.MAX_VALUE, c.getPreferredSize().height));
    }

    /** A small caption above a form control. */
    public static JPanel labeled(String caption, JComponent control) {
        JPanel p = new JPanel() {
            @Override public Dimension getMaximumSize() {
                return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
            }
        };
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setOpaque(false);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel l = label(caption, SMALL_BOLD, MUTED);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        l.setBorder(BorderFactory.createEmptyBorder(0, 2, 6, 0));
        control.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(l);
        p.add(control);
        return p;
    }

    /** Components in a horizontal row, flush left, separated by a fixed gap (no hidden edge padding). */
    public static JPanel rowLeft(int gap, JComponent... parts) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.X_AXIS));
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        for (int i = 0; i < parts.length; i++) {
            if (i > 0) p.add(Box.createHorizontalStrut(gap));
            p.add(parts[i]);
        }
        p.add(Box.createHorizontalGlue());
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, p.getPreferredSize().height));
        return p;
    }

    /** Two form controls side by side. */
    public static JPanel row(JComponent left, JComponent right) {
        JPanel p = new JPanel(new GridLayout(1, 2, 14, 0)) {
            @Override public Dimension getMaximumSize() {
                return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
            }
        };
        p.setOpaque(false);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(left);
        p.add(right);
        return p;
    }

    // ---------- colours ----------
    public static Color colorOf(String name) {
        switch (name == null ? "" : name) {
            case "Black":  return new Color(0x1C1C1C);
            case "White":  return new Color(0xE9E9E9);
            case "Grey":   return new Color(0x9A9A9A);
            case "Navy":   return new Color(0x1F2A44);
            case "Blue":   return new Color(0x3B6FB6);
            case "Red":    return new Color(0xC0392B);
            case "Green":  return new Color(0x4C8C5A);
            case "Beige":  return new Color(0xD8C3A5);
            case "Brown":  return new Color(0x7B5038);
            case "Pink":   return new Color(0xE8A0B4);
            case "Yellow": return new Color(0xE8C547);
            case "Purple": return new Color(0x7E57A6);
            case "Orange": return new Color(0xE08A3C);
            default:       return new Color(0xCCCCCC);
        }
    }

    /** Mixes a colour towards white (t = 0 keeps it, t = 1 gives white). */
    public static Color lighten(Color c, double t) {
        return new Color((int) (c.getRed() + (255 - c.getRed()) * t),
                (int) (c.getGreen() + (255 - c.getGreen()) * t),
                (int) (c.getBlue() + (255 - c.getBlue()) * t));
    }

    /** Perceived brightness of a colour, 0 (black) to 1 (white). */
    public static double luminance(Color c) {
        return (0.299 * c.getRed() + 0.587 * c.getGreen() + 0.114 * c.getBlue()) / 255;
    }

    /** Dark or light text, whichever reads better on the given background. */
    public static Color contrast(Color c) {
        double luminance = (0.299 * c.getRed() + 0.587 * c.getGreen() + 0.114 * c.getBlue()) / 255;
        return luminance > 0.6 ? new Color(0, 0, 0, 90) : new Color(255, 255, 255, 140);
    }

    /** Thin rounded outline used by text fields and combo boxes. */
    public static class RoundBorder extends AbstractBorder {
        private Color color;
        private final int radius;

        public RoundBorder(Color color, int radius) { this.color = color; this.radius = radius; }
        public void setColor(Color color) { this.color = color; }

        @Override public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.drawRoundRect(x, y, w - 1, h - 1, radius, radius);
            g2.dispose();
        }

        @Override public Insets getBorderInsets(Component c) { return new Insets(1, 1, 1, 1); }
    }
}
