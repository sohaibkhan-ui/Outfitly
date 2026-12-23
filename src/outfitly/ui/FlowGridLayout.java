package outfitly.ui;

import java.awt.*;
import javax.swing.SwingUtilities;

/**
 * Responsive grid: as many columns as fit (each at least minCellWidth wide), cells stretched to fill the row.
 * Used for the wardrobe grid, outfit cards and the outfit builder so they adapt to any window size.
 */
final class FlowGridLayout implements LayoutManager {
    private final int minW, cellH, hgap, vgap;
    private int lastPrefHeight = -1;

    FlowGridLayout(int minCellWidth, int cellHeight, int hgap, int vgap) {
        this.minW = minCellWidth;
        this.cellH = cellHeight;
        this.hgap = hgap;
        this.vgap = vgap;
    }

    private int columns(int width) { return Math.max(1, (width + hgap) / (minW + hgap)); }

    private int visibleCount(Container p) {
        int n = 0;
        for (Component c : p.getComponents()) if (c.isVisible()) n++;
        return n;
    }

    private int heightFor(Container p, int cols) {
        int rows = (visibleCount(p) + cols - 1) / cols;
        Insets in = p.getInsets();
        return in.top + in.bottom + (rows == 0 ? 0 : rows * cellH + (rows - 1) * vgap);
    }

    @Override public Dimension preferredLayoutSize(Container p) {
        Insets in = p.getInsets();
        int w = p.getWidth() - in.left - in.right;
        if (w <= 0) w = minW * 3 + hgap * 2;
        int h = heightFor(p, columns(w));
        lastPrefHeight = h;
        return new Dimension(in.left + in.right + minW, h);
    }

    @Override public Dimension minimumLayoutSize(Container p) { return preferredLayoutSize(p); }

    @Override public void layoutContainer(Container p) {
        Insets in = p.getInsets();
        int w = p.getWidth() - in.left - in.right;
        if (w <= 0) return;
        int cols = columns(w);
        int cellW = (w - (cols - 1) * hgap) / cols;
        int i = 0;
        for (Component c : p.getComponents()) {
            if (!c.isVisible()) continue;
            c.setBounds(in.left + (i % cols) * (cellW + hgap), in.top + (i / cols) * (cellH + vgap), cellW, cellH);
            i++;
        }
        int needed = heightFor(p, cols);
        if (needed != lastPrefHeight) { // the column count changed: ask the parent to resize this grid
            lastPrefHeight = needed;
            SwingUtilities.invokeLater(p::revalidate);
        }
    }

    @Override public void addLayoutComponent(String name, Component comp) { }
    @Override public void removeLayoutComponent(Component comp) { }
}
