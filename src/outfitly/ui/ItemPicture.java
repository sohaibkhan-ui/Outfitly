package outfitly.ui;

import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import javax.swing.JComponent;
import outfitly.model.ClothingItem;

/**
 * The one place that draws a clothing item: its own photo, shown whole on a soft backdrop, or a colour tile
 * when the item has no photo. Wardrobe cards, outfit cards, the outfit builder and the planner all use it,
 * so an item looks the same everywhere and its photo is never lost.
 */
final class ItemPicture extends JComponent {
    private final ClothingItem item;
    private final int arc;
    private BufferedImage cache;
    private int cw = -1, ch = -1;

    /** Flexible size: fills whatever space the layout gives it. */
    ItemPicture(ClothingItem item, int arc) {
        this.item = item;
        this.arc = arc;
    }

    /** Fixed square size, for thumbnails. */
    ItemPicture(ClothingItem item, int size, int arc) {
        this(item, arc);
        Dimension d = new Dimension(size, size);
        setPreferredSize(d);
        setMinimumSize(d);
        setMaximumSize(d);
        setToolTipText(item.getName());
    }

    @Override protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int w = getWidth(), h = getHeight();
        g.setClip(new RoundRectangle2D.Float(0, 0, w, h, arc, arc));

        BufferedImage img = Images.forItem(item);
        if (img != null) {
            g.setColor(Theme.SUBTLE);
            g.fillRect(0, 0, w, h);
            int pad = Math.max(3, Math.min(w, h) / 18);
            double s = Math.min((double) (w - 2 * pad) / img.getWidth(), (double) (h - 2 * pad) / img.getHeight());
            int dw = Math.max(1, (int) Math.round(img.getWidth() * s));
            int dh = Math.max(1, (int) Math.round(img.getHeight() * s));
            if (cache == null || cw != dw || ch != dh) {
                cache = Images.scale(img, dw, dh);
                cw = dw;
                ch = dh;
            }
            g.drawImage(cache, (w - dw) / 2, (h - dh) / 2, null);
        } else {
            Color c = Theme.colorOf(item.getColor());
            g.setPaint(new GradientPaint(0, 0, Theme.lighten(c, 0.25), 0, h, c));
            g.fillRect(0, 0, w, h);
            Color ink = Theme.contrast(c);
            int m = Math.min(w, h);
            g.setColor(ink);
            g.setFont(Theme.display(Math.max(10, Math.min(22, m / 6))));
            FontMetrics fm = g.getFontMetrics();
            String label = item.getCategory();
            int y = h / 2 + fm.getAscent() / 3 - (m >= 110 ? 6 : 0);
            g.drawString(label, (w - fm.stringWidth(label)) / 2, y);
            if (m >= 110) {
                g.setFont(Theme.ui(Font.PLAIN, 11));
                fm = g.getFontMetrics();
                String sub = "No photo";
                g.drawString(sub, (w - fm.stringWidth(sub)) / 2, y + fm.getHeight() + 4);
            }
        }
        g.dispose();
    }
}
