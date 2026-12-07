package hu.training.calculator.ui;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.util.List;
import java.util.stream.IntStream;

/**
 * The application icon: a small calculator drawn with Java2D in the sizes the window system
 * picks from.
 */
public final class AppIcon {

    /** The sizes the icon is drawn in. */
    static final List<Integer> SIZES = List.of(16, 20, 24, 32, 40, 48, 64, 128, 256);

    private static final Color BODY = new Color(0x1D6978);
    private static final Color SCREEN = new Color(0xE8F1F2);
    private static final Color KEY = new Color(0xFFFFFF);
    private static final Color ACCENT_KEY = new Color(0x8FD3DE);
    private static final int GRID = 3;

    private AppIcon() {
    }

    /**
     * Draws the icon in all sizes, for {@link java.awt.Window#setIconImages}.
     *
     * @return the images, from the smallest to the largest
     */
    public static List<Image> images() {
        return SIZES.stream().map(size -> (Image) draw(size)).toList();
    }

    /**
     * Draws the icon in one size.
     *
     * @param size the width and height in pixels
     * @return the image
     */
    static BufferedImage draw(int size) {
        BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            float unit = size / 16f;
            g.setColor(BODY);
            g.fill(new RoundRectangle2D.Float(2 * unit, 0, 12 * unit, 16 * unit, 3 * unit, 3 * unit));
            g.setColor(SCREEN);
            g.fill(new RoundRectangle2D.Float(3.5f * unit, 1.5f * unit, 9 * unit, 3.5f * unit, unit, unit));
            float pitch = 3 * unit;
            IntStream.range(0, GRID * GRID).forEach(i -> {
                g.setColor(i == GRID * GRID - 1 ? ACCENT_KEY : KEY);
                g.fill(new RoundRectangle2D.Float(3.5f * unit + i % GRID * pitch, 6.5f * unit + i / GRID * pitch,
                        2.2f * unit, 2.2f * unit, unit / 2, unit / 2));
            });
        } finally {
            g.dispose();
        }
        return image;
    }
}
