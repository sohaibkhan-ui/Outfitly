package outfitly.ui;

import java.awt.*;

/** A FlowLayout whose rows wrap to the container width (and report the wrapped height as preferred size). */
final class WrapLayout extends FlowLayout {
    private final int widthHint;

    /** widthHint is used for the first size calculation, before the container has a real width. */
    WrapLayout(int align, int hgap, int vgap, int widthHint) {
        super(align, hgap, vgap);
        this.widthHint = widthHint;
    }

    @Override public Dimension preferredLayoutSize(Container target) { return size(target); }
    @Override public Dimension minimumLayoutSize(Container target) { return size(target); }

    private Dimension size(Container target) {
        synchronized (target.getTreeLock()) {
            int width = target.getWidth() > 0 ? target.getWidth() : widthHint;
            Insets in = target.getInsets();
            int maxRow = width - in.left - in.right - getHgap() * 2;
            int totalW = 0, totalH = 0, rowW = 0, rowH = 0;
            for (Component c : target.getComponents()) {
                if (!c.isVisible()) continue;
                Dimension d = c.getPreferredSize();
                if (rowW > 0 && rowW + getHgap() + d.width > maxRow) {
                    totalW = Math.max(totalW, rowW);
                    totalH += rowH + getVgap();
                    rowW = 0;
                    rowH = 0;
                }
                rowW += (rowW > 0 ? getHgap() : 0) + d.width;
                rowH = Math.max(rowH, d.height);
            }
            totalW = Math.max(totalW, rowW);
            totalH += rowH;
            return new Dimension(totalW + in.left + in.right + getHgap() * 2,
                    totalH + in.top + in.bottom + getVgap() * 2);
        }
    }
}
