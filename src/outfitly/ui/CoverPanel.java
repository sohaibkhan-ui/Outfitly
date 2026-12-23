package outfitly.ui;

import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JComponent;

/** A bundled photo shown cropped to fill a rounded rectangle (used in empty states). */
final class CoverPanel extends JComponent {
    private final CoverImage image;
    private final int arc;

    CoverPanel(String resource, double focusX, double focusY, int arc) {
        this.image = new CoverImage(resource, 1400, focusX, focusY);
        this.arc = arc;
        setOpaque(false);
    }

    @Override protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setClip(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), arc, arc));
        if (image.isAvailable()) image.paint(g, 0, 0, getWidth(), getHeight());
        else {
            g.setColor(Theme.SUBTLE);
            g.fillRect(0, 0, getWidth(), getHeight());
        }
        g.dispose();
    }
}
