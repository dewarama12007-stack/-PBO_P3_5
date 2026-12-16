package cineverse.katalog.util;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.AffineTransform;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BaseMultiResolutionImage;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.lang.ref.SoftReference;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageOutputStream;
import javax.swing.ImageIcon;
import javax.swing.JComponent;

public final class ImageUtil {

    private static final Map<String, SoftReference<BufferedImage>> PATH_CACHE = new ConcurrentHashMap<>();
    private static final Map<String, SoftReference<ImageIcon>> THUMB_CACHE = new ConcurrentHashMap<>();

    private ImageUtil() {
    }

    public static void clearPosterCache() {
        PATH_CACHE.clear();
        THUMB_CACHE.clear();
    }

    public static BufferedImage loadPosterImage(byte[] posterData, String posterPath, String fallbackTitle) {
        if (posterPath != null && !posterPath.isBlank()) {
            SoftReference<BufferedImage> ref = PATH_CACHE.get(posterPath);
            BufferedImage cached = ref != null ? ref.get() : null;
            if (cached != null) {
                return cached;
            }
            BufferedImage fromPath = readPosterFromPathOrResource(posterPath);
            if (fromPath != null) {
                PATH_CACHE.put(posterPath, new SoftReference<>(fromPath));
                return fromPath;
            }
        }

        if (posterData != null && posterData.length > 0) {
            try (ByteArrayInputStream bais = new ByteArrayInputStream(posterData)) {
                BufferedImage img = ImageIO.read(bais);
                if (img != null) {
                    return img;
                }
            } catch (IOException ignored) {
            }
        }

        return createPlaceholder(400, 600, fallbackTitle != null && !fallbackTitle.isBlank() ? fallbackTitle : "Belum Ada Poster");
    }

    public static BufferedImage readPosterFromPathOrResource(String posterPath) {
        if (posterPath == null || posterPath.isBlank()) {
            return null;
        }
        String cleanPath = posterPath.replace('\\', '/');
        File[] candidates = {
            new File(cleanPath),
            new File("src/main/java/cineverse/" + cleanPath),
            new File("src/main/resources/" + cleanPath)
        };
        for (File file : candidates) {
            if (file.exists() && file.isFile()) {
                try {
                    BufferedImage img = ImageIO.read(file);
                    if (img != null) {
                        return img;
                    }
                } catch (IOException ignored) {
                }
            }
        }

        String[] resCandidates = {
            cleanPath.startsWith("/") ? cleanPath : "/" + cleanPath,
            "/cineverse/" + (cleanPath.startsWith("/") ? cleanPath.substring(1) : cleanPath)
        };
        for (String resPath : resCandidates) {
            try (InputStream is = ImageUtil.class.getResourceAsStream(resPath)) {
                if (is != null) {
                    BufferedImage img = ImageIO.read(is);
                    if (img != null) {
                        return img;
                    }
                }
            } catch (IOException ignored) {
            }
        }
        return null;
    }

    public static byte[] readOptimizedPosterBlob(String posterPath) {
        BufferedImage img = readPosterFromPathOrResource(posterPath);
        return toCompressedJpegBytes(img, 500, 0.90f);
    }

    public static byte[] toCompressedJpegBytes(BufferedImage image, int maxW, float quality) {
        if (image == null) {
            return null;
        }
        int srcW = Math.max(1, image.getWidth());
        int srcH = Math.max(1, image.getHeight());
        int dstW = srcW > maxW ? maxW : srcW;
        int dstH = (int) Math.max(1, Math.round((double) srcH * dstW / srcW));

        BufferedImage scaled = progressiveScale(image, dstW, dstH);
        BufferedImage rgb = new BufferedImage(dstW, dstH, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2 = rgb.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2.setColor(new Color(10, 15, 36));
        g2.fillRect(0, 0, dstW, dstH);
        g2.drawImage(scaled, 0, 0, dstW, dstH, null);
        g2.dispose();

        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            Iterator<ImageWriter> writers = ImageIO.getImageWritersByFormatName("jpg");
            if (writers.hasNext()) {
                ImageWriter writer = writers.next();
                try (ImageOutputStream ios = ImageIO.createImageOutputStream(baos)) {
                    writer.setOutput(ios);
                    ImageWriteParam param = writer.getDefaultWriteParam();
                    if (param.canWriteCompressed()) {
                        param.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
                        param.setCompressionQuality(quality);
                    }
                    writer.write(null, new IIOImage(rgb, null, null), param);
                } finally {
                    writer.dispose();
                }
                return baos.toByteArray();
            }
            ImageIO.write(rgb, "jpg", baos);
            return baos.toByteArray();
        } catch (IOException e) {
            return null;
        }
    }

    public static BufferedImage progressiveScale(BufferedImage src, int targetW, int targetH) {
        int tw = Math.max(1, targetW);
        int th = Math.max(1, targetH);
        BufferedImage current = src;
        int cw = current.getWidth();
        int ch = current.getHeight();

        while (cw / 2 >= tw && ch / 2 >= th) {
            cw = Math.max(tw, cw / 2);
            ch = Math.max(th, ch / 2);
            BufferedImage step = new BufferedImage(cw, ch, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = step.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g.drawImage(current, 0, 0, cw, ch, null);
            g.dispose();
            current = step;
        }

        if (cw == tw && ch == th) {
            return current;
        }

        BufferedImage out = new BufferedImage(tw, th, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = out.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.drawImage(current, 0, 0, tw, th, null);
        g.dispose();
        return out;
    }

    public static BufferedImage renderCoverCrop(BufferedImage src, int targetW, int targetH, int cornerRadius) {
        if (src == null) {
            src = createPlaceholder(targetW, targetH, "Poster");
        }
        int tw = Math.max(1, targetW);
        int th = Math.max(1, targetH);

        double srcRatio = (double) src.getWidth() / Math.max(1, src.getHeight());
        double dstRatio = (double) tw / Math.max(1, th);
        int cropX;
        int cropY;
        int cropW;
        int cropH;

        if (srcRatio > dstRatio) {
            cropH = src.getHeight();
            cropW = Math.max(1, (int) Math.round(cropH * dstRatio));
            cropX = Math.max(0, (src.getWidth() - cropW) / 2);
            cropY = 0;
        } else {
            cropW = src.getWidth();
            cropH = Math.max(1, (int) Math.round(cropW / dstRatio));
            cropX = 0;
            cropY = Math.max(0, (src.getHeight() - cropH) / 4);
        }

        cropW = Math.min(cropW, src.getWidth() - cropX);
        cropH = Math.min(cropH, src.getHeight() - cropY);
        BufferedImage sub = src.getSubimage(cropX, cropY, Math.max(1, cropW), Math.max(1, cropH));
        BufferedImage sharp = progressiveScale(sub, tw, th);

        BufferedImage output = new BufferedImage(tw, th, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = output.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        Shape oldClip = g2.getClip();
        if (cornerRadius > 0) {
            g2.clip(new RoundRectangle2D.Float(0, 0, tw, th, cornerRadius, cornerRadius));
        }
        g2.drawImage(sharp, 0, 0, null);
        g2.setClip(oldClip);
        g2.setComposite(AlphaComposite.SrcOver);
        g2.setColor(new Color(255, 255, 255, 36));
        if (cornerRadius > 0) {
            g2.drawRoundRect(0, 0, tw - 1, th - 1, cornerRadius, cornerRadius);
        } else {
            g2.drawRect(0, 0, tw - 1, th - 1);
        }
        g2.dispose();
        return output;
    }

    public static ImageIcon createRoundedPosterIcon(BufferedImage src, int targetW, int targetH, int cornerRadius) {
        BufferedImage img1x = renderCoverCrop(src, targetW, targetH, cornerRadius);
        BufferedImage img2x = renderCoverCrop(src, targetW * 2, targetH * 2, cornerRadius * 2);
        Image multi = new BaseMultiResolutionImage(img1x, img2x);
        return new ImageIcon(multi);
    }

    public static ImageIcon createCachedThumbnailIcon(
            byte[] posterData, String posterPath, String fallbackTitle, int targetW, int targetH, int cornerRadius) {
        String key = (posterPath != null && !posterPath.isBlank() ? posterPath : "blob:" + (posterData != null ? posterData.length : 0) + ":" + fallbackTitle)
                + "@" + targetW + "x" + targetH + "r" + cornerRadius;
        SoftReference<ImageIcon> ref = THUMB_CACHE.get(key);
        ImageIcon cached = ref != null ? ref.get() : null;
        if (cached != null) {
            return cached;
        }
        BufferedImage img = loadPosterImage(posterData, posterPath, fallbackTitle);
        ImageIcon icon = createRoundedPosterIcon(img, targetW, targetH, cornerRadius);
        THUMB_CACHE.put(key, new SoftReference<>(icon));
        return icon;
    }

    public static void deleteUploadedPosterFile(String posterPath) {
        if (posterPath == null || !posterPath.replace('\\', '/').startsWith("posters/upload_")) {
            return;
        }
        String cleanPath = posterPath.replace('\\', '/');
        PATH_CACHE.remove(posterPath);
        THUMB_CACHE.keySet().removeIf(k -> k.startsWith(posterPath + "@"));
        File[] candidates = {
            new File(cleanPath),
            new File("src/main/java/cineverse/" + cleanPath),
            new File("src/main/resources/" + cleanPath)
        };
        for (File file : candidates) {
            if (file.exists() && file.isFile()) {
                file.delete();
            }
        }
    }

    public static ImageIcon createGalleryCardPosterIcon(
            BufferedImage src, int targetW, int targetH, int rank, double score, boolean isAnime) {
        BufferedImage output = renderCoverCrop(src, targetW, targetH, 14);
        Graphics2D g2 = output.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_LCD_HRGB);
        paintCardOverlays(g2, targetW, targetH, 14, rank, score, null, isAnime);
        g2.dispose();
        return new ImageIcon(output);
    }

    public static void drawVectorStar(Graphics2D g2, double cx, double cy, double outerR, double innerR) {
        Path2D.Double star = new Path2D.Double();
        for (int i = 0; i < 10; i++) {
            double angle = Math.toRadians(-90 + i * 36);
            double r = (i % 2 == 0) ? outerR : innerR;
            double x = cx + Math.cos(angle) * r;
            double y = cy + Math.sin(angle) * r;
            if (i == 0) {
                star.moveTo(x, y);
            } else {
                star.lineTo(x, y);
            }
        }
        star.closePath();
        g2.fill(star);
    }

    private static void paintCardOverlays(
            Graphics2D g2, int w, int h, int radius, int rank, double score, String topBadgeText, boolean isAnime) {
        Shape oldClip = g2.getClip();
        g2.clip(new RoundRectangle2D.Float(0, 0, w, h, radius, radius));

        GradientPaint bottomVignette = new GradientPaint(
                0, (float) (h * 0.56), new Color(10, 15, 36, 0),
                0, h, new Color(10, 15, 36, 225)
        );
        g2.setPaint(bottomVignette);
        g2.fillRect(0, (int) (h * 0.56), w, h - (int) (h * 0.56));

        GradientPaint topVignette = new GradientPaint(
                0, 0, new Color(10, 15, 36, 130),
                0, 48, new Color(10, 15, 36, 0)
        );
        g2.setPaint(topVignette);
        g2.fillRect(0, 0, w, 48);

        if (topBadgeText != null && !topBadgeText.isBlank()) {
            g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
            FontMetrics fm = g2.getFontMetrics();
            int bw = fm.stringWidth(topBadgeText) + 18;
            g2.setColor(new Color(8, 13, 34, 215));
            g2.fillRoundRect(10, 10, bw, 24, 12, 12);
            g2.setColor(new Color(251, 191, 36, 145));
            g2.drawRoundRect(10, 10, bw - 1, 23, 12, 12);
            g2.setColor(new Color(251, 191, 36));
            g2.drawString(topBadgeText, 19, 26);
        } else if (rank > 0) {
            String rankTxt = "#" + rank;
            g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
            FontMetrics fm = g2.getFontMetrics();
            int rw = Math.max(28, fm.stringWidth(rankTxt) + 12);
            if (rank == 1) {
                g2.setPaint(new GradientPaint(10, 10, new Color(245, 158, 11), 10 + rw, 36, new Color(217, 119, 6)));
                g2.fillRoundRect(10, 10, rw, 26, 13, 13);
                g2.setColor(new Color(254, 243, 199, 180));
                g2.drawRoundRect(10, 10, rw - 1, 25, 13, 13);
                g2.setColor(Color.WHITE);
            } else {
                g2.setColor(new Color(10, 15, 36, 200));
                g2.fillRoundRect(10, 10, rw, 26, 13, 13);
                g2.setColor(isAnime ? new Color(236, 72, 153, 150) : new Color(255, 255, 255, 65));
                g2.drawRoundRect(10, 10, rw - 1, 25, 13, 13);
                g2.setColor(Color.WHITE);
            }
            g2.drawString(rankTxt, 10 + (rw - fm.stringWidth(rankTxt)) / 2, 27);
        }

        if (score > 0) {
            String scoreTxt = String.format(Locale.US, "%.2f", score);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
            FontMetrics fm = g2.getFontMetrics();
            int sw = fm.stringWidth(scoreTxt) + 28;
            int sh = 24;
            int sx = w - sw - 10;
            int sy = h - sh - 10;
            g2.setPaint(new GradientPaint(sx, sy, new Color(245, 158, 11), sx + sw, sy + sh, new Color(250, 204, 21)));
            g2.fillRoundRect(sx, sy, sw, sh, 12, 12);
            g2.setColor(new Color(254, 243, 199, 180));
            g2.drawRoundRect(sx, sy, sw - 1, sh - 1, 12, 12);
            g2.setColor(new Color(15, 23, 42));
            drawVectorStar(g2, sx + 12.0, sy + 12.0, 5.2, 2.3);
            g2.drawString(scoreTxt, sx + 21, sy + 16);
        }

        g2.setClip(oldClip);
    }

    public static UploadResult processUploadedImage(File sourceFile, String kodeFilm) throws IOException {
        BufferedImage raw = ImageIO.read(sourceFile);
        if (raw == null) {
            throw new IOException("Format file gambar tidak dikenali. Gunakan JPG, JPEG, atau PNG.");
        }
        File postersDir = new File("src/main/java/cineverse/posters");
        if (!postersDir.exists()) {
            postersDir = new File("posters");
            if (!postersDir.exists()) {
                postersDir.mkdirs();
            }
        }
        String safeCode = (kodeFilm == null || kodeFilm.isBlank())
                ? "CUSTOM"
                : kodeFilm.replaceAll("[^a-zA-Z0-9_-]", "_");

        String ext = getExtension(sourceFile.getName());
        String fileName = "upload_" + safeCode + "_" + System.currentTimeMillis() + "." + ext;
        File destFile = new File(postersDir, fileName);
        Files.copy(sourceFile.toPath(), destFile.toPath(), StandardCopyOption.REPLACE_EXISTING);

        byte[] blobBytes = toCompressedJpegBytes(raw, 500, 0.90f);
        String relPath = "posters/" + fileName;
        PATH_CACHE.put(relPath, new SoftReference<>(raw));
        return new UploadResult(relPath, blobBytes, raw);
    }

    private static String getExtension(String name) {
        int idx = name.lastIndexOf('.');
        if (idx > 0 && idx < name.length() - 1) {
            String ext = name.substring(idx + 1).toLowerCase();
            if (ext.equals("png") || ext.equals("jpg") || ext.equals("jpeg")) {
                return ext;
            }
        }
        return "jpg";
    }

    public static BufferedImage createPlaceholder(int w, int h, String label) {
        BufferedImage img = new BufferedImage(Math.max(1, w), Math.max(1, h), BufferedImage.TYPE_INT_RGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_LCD_HRGB);
        g2.setPaint(new GradientPaint(0, 0, new Color(21, 26, 48), w, h, new Color(10, 15, 36)));
        g2.fillRect(0, 0, w, h);
        g2.setColor(new Color(96, 165, 250, 90));
        g2.setStroke(new BasicStroke(1.5f));
        g2.drawRoundRect(10, 10, Math.max(1, w - 21), Math.max(1, h - 21), 16, 16);
        g2.setColor(new Color(148, 163, 184));
        g2.setFont(new Font("Segoe UI", Font.BOLD, Math.max(12, w / 16)));
        FontMetrics fm = g2.getFontMetrics();
        String shortLabel = label == null ? "Poster" : (label.length() > 18 ? label.substring(0, 16) + ".." : label);
        g2.drawString(shortLabel, Math.max(8, (w - fm.stringWidth(shortLabel)) / 2), h / 2);
        g2.dispose();
        return img;
    }

    @SuppressWarnings("serial")
    public static final class PosterCanvas extends JComponent {
        private BufferedImage source;
        private BufferedImage cachedScaled;
        private int cachedPhysW = -1;
        private int cachedPhysH = -1;
        private int cornerRadius;
        private int rank = 0;
        private double score = 0.0;
        private String topBadgeText = null;
        private boolean isAnime = false;
        private boolean overlayEnabled = false;
        private Color borderColor = new Color(255, 255, 255, 38);

        public PosterCanvas(BufferedImage source, int prefW, int prefH, int cornerRadius) {
            this.source = source;
            this.cornerRadius = cornerRadius;
            setPreferredSize(new Dimension(prefW, prefH));
            setMinimumSize(new Dimension(prefW, prefH));
            setOpaque(false);
        }

        public void setPosterImage(BufferedImage img) {
            this.source = img;
            this.cachedScaled = null;
            this.cachedPhysW = -1;
            this.cachedPhysH = -1;
            repaint();
        }

        public void setOverlay(int rank, double score, boolean isAnime) {
            this.rank = rank;
            this.score = score;
            this.isAnime = isAnime;
            this.overlayEnabled = true;
            repaint();
        }

        public void setTopBadgeText(String text) {
            this.topBadgeText = text;
            this.overlayEnabled = true;
            repaint();
        }

        public void setBorderColor(Color c) {
            this.borderColor = c;
            repaint();
        }

        public void enableClickableCursor() {
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics g) {
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) {
                return;
            }

            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_LCD_HRGB);
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

            AffineTransform tx = g2.getTransform();
            double scaleX = Math.max(1.0, tx.getScaleX());
            double scaleY = Math.max(1.0, tx.getScaleY());
            int physW = Math.max(1, (int) Math.round(w * scaleX));
            int physH = Math.max(1, (int) Math.round(h * scaleY));

            if (cachedScaled == null || cachedPhysW != physW || cachedPhysH != physH) {
                BufferedImage img = source != null ? source : createPlaceholder(physW, physH, "Poster");
                cachedScaled = renderCoverCrop(img, physW, physH, 0);
                cachedPhysW = physW;
                cachedPhysH = physH;
            }

            Shape oldClip = g2.getClip();
            RoundRectangle2D.Float clip = new RoundRectangle2D.Float(0, 0, w, h, cornerRadius, cornerRadius);
            g2.clip(clip);
            g2.drawImage(cachedScaled, 0, 0, w, h, null);

            if (overlayEnabled) {
                paintCardOverlays(g2, w, h, cornerRadius, rank, score, topBadgeText, isAnime);
            }

            g2.setClip(oldClip);
            g2.setColor(borderColor);
            g2.setStroke(new BasicStroke(1.2f));
            g2.drawRoundRect(0, 0, w - 1, h - 1, cornerRadius, cornerRadius);
            g2.dispose();
        }
    }

    public static class UploadResult {
        private final String relativePath;
        private final byte[] blobBytes;
        private final BufferedImage bufferedImage;

        public UploadResult(String relativePath, byte[] blobBytes, BufferedImage bufferedImage) {
            this.relativePath = relativePath;
            this.blobBytes = blobBytes;
            this.bufferedImage = bufferedImage;
        }

        public String getRelativePath() {
            return relativePath;
        }

        public byte[] getBlobBytes() {
            return blobBytes;
        }

        public BufferedImage getBufferedImage() {
            return bufferedImage;
        }
    }
}
