package outfitly.ui;

import java.awt.*;
import javax.swing.JPanel;

/** A panel with rounded corners, an optional outline and an optional soft drop shadow (used for cards). */
public class RoundPanel extends JPanel {
    private static final int SHADOW = 6;

    private final int radius;
    private final Color outline;
    private boolean shadow;

    public RoundPanel(int radius, Color background, Color outline) {
        this.radius = radius;
        this.outline = outline;
        setBackground(background);
        setOpaque(false);
    }

    /** Adds a soft shadow under the card. The shadow gutter is excluded from the content area. */
    public RoundPanel shadow() {
        this.shadow = true;
        revalidate();
        return this;
    }

    @Override public Insets getInsets() {
        Insets i = super.getInsets();
        return shadow ? new Insets(i.top, i.left, i.bottom + SHADOW, i.right) : i;
    }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth() - 1;
        int h = getHeight() - 1 - (shadow ? SHADOW : 0);
        if (shadow) {
            for (int i = SHADOW; i >= 1; i--) {
                g2.setColor(new Color(60, 40, 20, 5 + (SHADOW - i) * 2));
                g2.fillRoundRect(1, i, w - 2, h, radius, radius);
            }
        }
        g2.setColor(getBackground());
        g2.fillRoundRect(0, 0, w, h, radius, radius);
        if (outline != null) {
            g2.setColor(outline);
            g2.drawRoundRect(0, 0, w, h, radius, radius);
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
