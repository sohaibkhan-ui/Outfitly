package outfitly.ui;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.net.URL;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import javax.imageio.ImageIO;
import javax.imageio.ImageReadParam;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import outfitly.model.ClothingItem;

/**
 * Loads and caches the pictures the app uses: the bundled photos in assets/images and the clothing photos
 * the user adds. Large photos are decoded at reduced size (sub-sampling), so a 24-megapixel image
 * costs a few megabytes instead of hundreds.
 */
final class Images {
    private Images() {}

    private static final Map<String, BufferedImage> CACHE = new HashMap<>();
    private static final BufferedImage MISSING = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);

    /** An image bundled with the app (for example /assets/images/login-fashion.jpg), or null if absent. */
    static BufferedImage resource(String path, int maxDim) {
        String key = "res:" + path + "@" + maxDim;
        BufferedImage cached = CACHE.get(key);
        if (cached != null) return cached == MISSING ? null : cached;
        BufferedImage img = null;
        try {
            URL url = Images.class.getResource(path);
            if (url != null) {
                try (ImageInputStream in = ImageIO.createImageInputStream(url.openStream())) {
                    img = read(in, maxDim);
                }
            }
        } catch (Exception ignored) { }
        CACHE.put(key, img == null ? MISSING : img);
        return img;
    }

    /** A photo from disk, decoded at reduced size. Returns null if the file is missing or unreadable. */
    static BufferedImage file(File f, int maxDim) {
        if (f == null || !f.isFile()) return null;
        String key = "file:" + f.getAbsolutePath() + "@" + maxDim + "@" + f.lastModified();
        BufferedImage cached = CACHE.get(key);
        if (cached != null) return cached == MISSING ? null : cached;
        BufferedImage img = null;
        try (ImageInputStream in = ImageIO.createImageInputStream(f)) {
            img = read(in, maxDim);
        } catch (Exception ignored) { }
        CACHE.put(key, img == null ? MISSING : img);
        return img;
    }

    /** The photo of a clothing item, or null if it has none (or the file can no longer be read). */
    static BufferedImage forItem(ClothingItem item) {
        String path = item.getImagePath();
        if (path == null || path.isEmpty()) return null;
        return file(new File(path), 700);
    }

    private static BufferedImage read(ImageInputStream in, int maxDim) throws Exception {
        if (in == null) return null;
        Iterator<ImageReader> readers = ImageIO.getImageReaders(in);
        if (!readers.hasNext()) return null;
        ImageReader reader = readers.next();
        try {
            reader.setInput(in, true, true);
            int w = reader.getWidth(0), h = reader.getHeight(0);
            int sub = Math.max(1, Math.max(w, h) / maxDim);
            ImageReadParam param = reader.getDefaultReadParam();
            param.setSourceSubsampling(sub, sub, 0, 0);
            return reader.read(0, param);
        } finally {
            reader.dispose();
        }
    }

    /** High-quality resize: halves repeatedly, then a final bicubic step. */
    static BufferedImage scale(BufferedImage src, int w, int h) {
        w = Math.max(1, w);
        h = Math.max(1, h);
        BufferedImage img = src;
        int iw = src.getWidth(), ih = src.getHeight();
        int guard = 0;
        while ((iw > w * 2 || ih > h * 2) && guard++ < 8) {
            iw = Math.max(w, iw / 2);
            ih = Math.max(h, ih / 2);
            img = step(img, iw, ih);
        }
        return (img.getWidth() == w && img.getHeight() == h) ? img : step(img, w, h);
    }

    private static BufferedImage step(BufferedImage src, int w, int h) {
        BufferedImage out = new BufferedImage(w, h,
                src.getTransparency() == Transparency.OPAQUE ? BufferedImage.TYPE_INT_RGB : BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = out.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.drawImage(src, 0, 0, w, h, null);
        g.dispose();
        return out;
    }
}
