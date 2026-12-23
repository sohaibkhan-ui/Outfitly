package outfitly.ui;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

/**
 * A bundled photo drawn to fill an area (like CSS "cover"). The resized copy is cached, so repainting is cheap.
 * focusX / focusY (0..1) choose which part of the photo stays visible when it has to be cropped.
 */
final class CoverImage {
    private final BufferedImage src;
    private final double fx, fy;
    private BufferedImage cache;
    private int cw = -1, ch = -1;
    private BufferedImage zoomCache;
    private String zoomKey = "";

    CoverImage(String resource, int maxDim, double focusX, double focusY) {
        this.src = Images.resource(resource, maxDim);
        this.fx = focusX;
        this.fy = focusY;
    }

    boolean isAvailable() { return src != null; }

    void paint(Graphics2D g, int x, int y, int w, int h) {
        if (src == null || w <= 0 || h <= 0) return;
        if (cache == null || cw != w || ch != h) {
            double s = Math.max((double) w / src.getWidth(), (double) h / src.getHeight());
            int dw = Math.max(w, (int) Math.ceil(src.getWidth() * s));
            int dh = Math.max(h, (int) Math.ceil(src.getHeight() * s));
            BufferedImage scaled = Images.scale(src, dw, dh);
            int sx = Math.max(0, Math.min(dw - w, (int) Math.round((dw - w) * fx)));
            int sy = Math.max(0, Math.min(dh - h, (int) Math.round((dh - h) * fy)));
            cache = scaled.getSubimage(sx, sy, w, h);
            cw = w;
            ch = h;
        }
        g.drawImage(cache, x, y, null);
    }

    /**
     * Draws the photo zoomed in on one spot. (cx, cy) is the point of interest as a fraction of the photo
     * (0..1) and zoom > 1 magnifies it. Used for the Home banner so the clothes rack stays visible.
     */
    void paintZoom(Graphics2D g, int x, int y, int w, int h, double cx, double cy, double zoom) {
        if (src == null || w <= 0 || h <= 0) return;
        String key = w + "x" + h + "@" + cx + "," + cy + "," + zoom;
        if (!key.equals(zoomKey)) {
            double s = Math.max((double) w / src.getWidth(), (double) h / src.getHeight()) * zoom;
            int dw = Math.max(w, (int) Math.ceil(src.getWidth() * s));
            int dh = Math.max(h, (int) Math.ceil(src.getHeight() * s));
            BufferedImage scaled = Images.scale(src, dw, dh);
            int sx = Math.max(0, Math.min(dw - w, (int) Math.round(cx * dw - w / 2.0)));
            int sy = Math.max(0, Math.min(dh - h, (int) Math.round(cy * dh - h / 2.0)));
            zoomCache = scaled.getSubimage(sx, sy, w, h);
            zoomKey = key;
        }
        g.drawImage(zoomCache, x, y, null);
    }
}
