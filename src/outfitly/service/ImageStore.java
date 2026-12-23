package outfitly.service;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Iterator;
import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageReadParam;
import javax.imageio.ImageReader;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageInputStream;
import javax.imageio.stream.ImageOutputStream;

/**
 * Keeps the user's clothing photos in the app's own "wardrobe" folder (the Java version of the Flutter
 * app's private wardrobe folder). A picked photo is copied in, shrunk to at most 1080 px wide and saved at
 * quality 80, exactly like the image picker settings used in the Flutter app. Only the file path is stored
 * with the clothing item.
 */
public final class ImageStore {
    private ImageStore() {}

    public static final Path DIR = Paths.get(System.getProperty("user.home"), "Outfitly", "wardrobe");
    public static final int MAX_WIDTH = 1080;
    public static final float JPEG_QUALITY = 0.8f;
    private static int counter = 0;

    /** Copies the picked photo into the wardrobe folder and returns the absolute path of the saved copy. */
    public static synchronized String save(File picked) throws IOException {
        BufferedImage src = read(picked);
        if (src == null) throw new IOException("This file is not a picture that can be read.");
        BufferedImage img = shrink(src, MAX_WIDTH);
        boolean alpha = src.getColorModel().hasAlpha();

        Files.createDirectories(DIR);
        Path target = DIR.resolve(System.currentTimeMillis() + "_" + (counter++) + (alpha ? ".png" : ".jpg"));
        if (alpha) {
            ImageIO.write(img, "png", target.toFile());
        } else {
            writeJpeg(toRgb(img), target.toFile());
        }
        return target.toAbsolutePath().toString();
    }

    /** True if the path points inside the app's wardrobe folder (so the app owns the file). */
    public static boolean isManaged(String path) {
        if (path == null || path.isEmpty()) return false;
        Path p = Paths.get(path).toAbsolutePath().normalize();
        return p.startsWith(DIR.toAbsolutePath().normalize());
    }

    /** Deletes a photo, but only if it lives in the wardrobe folder; the user's own files are never touched. */
    public static void deleteIfManaged(String path) {
        if (!isManaged(path)) return;
        try {
            Files.deleteIfExists(Paths.get(path));
        } catch (IOException ignored) { }
    }

    // ---------- helpers ----------

    private static BufferedImage read(File f) throws IOException {
        try (ImageInputStream in = ImageIO.createImageInputStream(f)) {
            if (in == null) return null;
            Iterator<ImageReader> readers = ImageIO.getImageReaders(in);
            if (!readers.hasNext()) return null;
            ImageReader reader = readers.next();
            try {
                reader.setInput(in, true, true);
                int sub = Math.max(1, reader.getWidth(0) / MAX_WIDTH); // decode large photos at reduced size
                ImageReadParam param = reader.getDefaultReadParam();
                param.setSourceSubsampling(sub, sub, 0, 0);
                return reader.read(0, param);
            } finally {
                reader.dispose();
            }
        }
    }

    private static BufferedImage shrink(BufferedImage src, int maxWidth) {
        if (src.getWidth() <= maxWidth) return src;
        int w = maxWidth;
        int h = Math.max(1, Math.round((float) src.getHeight() * maxWidth / src.getWidth()));
        BufferedImage cur = src;
        int cw = src.getWidth(), ch = src.getHeight();
        while (cw > w * 2) { // halve repeatedly for a smooth result
            cw = Math.max(w, cw / 2);
            ch = Math.max(h, ch / 2);
            cur = resize(cur, cw, ch);
        }
        return resize(cur, w, h);
    }

    private static BufferedImage resize(BufferedImage src, int w, int h) {
        BufferedImage out = new BufferedImage(w, h,
                src.getColorModel().hasAlpha() ? BufferedImage.TYPE_INT_ARGB : BufferedImage.TYPE_INT_RGB);
        Graphics2D g = out.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.drawImage(src, 0, 0, w, h, null);
        g.dispose();
        return out;
    }

    private static BufferedImage toRgb(BufferedImage src) {
        if (src.getType() == BufferedImage.TYPE_INT_RGB) return src;
        BufferedImage rgb = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_RGB);
        Graphics2D g = rgb.createGraphics();
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, rgb.getWidth(), rgb.getHeight());
        g.drawImage(src, 0, 0, null);
        g.dispose();
        return rgb;
    }

    private static void writeJpeg(BufferedImage img, File file) throws IOException {
        ImageWriter writer = ImageIO.getImageWritersByFormatName("jpeg").next();
        try (ImageOutputStream out = ImageIO.createImageOutputStream(file)) {
            ImageWriteParam param = writer.getDefaultWriteParam();
            param.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
            param.setCompressionQuality(JPEG_QUALITY);
            writer.setOutput(out);
            writer.write(null, new IIOImage(img, null, null), param);
        } finally {
            writer.dispose();
        }
    }
}
