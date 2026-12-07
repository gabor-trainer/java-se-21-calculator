package hu.training.calculator.ui;

import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.util.List;
import java.util.stream.IntStream;

/**
 * The application icon: a small calculator drawn with Java2D in the sizes the window system
 * picks from. The drawing is laid out on a 16 × 16 unit grid, like the {@link IconShape}s.
 */
public final class AppIcon {

    /** The sizes the icon is drawn in. */
    static final List<Integer> SIZES = List.of(16, 20, 24, 32, 40, 48, 64, 128, 256);

    private static final int GRID = 3;
    private static final float UNITS = 16f;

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
            float unit = size / UNITS;
            g.setColor(Theme.ACCENT);
            g.fill(new RoundRectangle2D.Float(2 * unit, 0, 12 * unit, 16 * unit, 3 * unit, 3 * unit));
            g.setColor(Theme.APP_ICON_SCREEN);
            g.fill(new RoundRectangle2D.Float(3.5f * unit, 1.5f * unit, 9 * unit, 3.5f * unit, unit, unit));
            float pitch = 3 * unit;
            IntStream.range(0, GRID * GRID).forEach(i -> {
                g.setColor(i == GRID * GRID - 1 ? Theme.APP_ICON_ACCENT_KEY : Theme.APP_ICON_KEY);
                g.fill(new RoundRectangle2D.Float(3.5f * unit + i % GRID * pitch, 6.5f * unit + i / GRID * pitch,
                        2.2f * unit, 2.2f * unit, unit / 2, unit / 2));
            });
        } finally {
            g.dispose();
        }
        return image;
    }
}
