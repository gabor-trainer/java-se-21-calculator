package hu.training.calculator.ui;

import java.awt.BasicStroke;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.Objects;
import javax.swing.Icon;

/**
 * An icon drawn with Java2D from an {@link IconShape}, so it is sharp at any display scale. It
 * paints in the foreground colour of the component it is painted on, so it follows the
 * enabled, hover and pressed colours of its button.
 */
final class VectorIcon implements Icon {

    private final IconShape shape;
    private final int size;

    /**
     * Creates an icon.
     *
     * @param shape the glyph
     * @param size  the width and height in logical pixels
     */
    VectorIcon(IconShape shape, int size) {
        this.shape = Objects.requireNonNull(shape, "shape");
        if (size <= 0) {
            throw new IllegalArgumentException("Icon size must be positive: " + size);
        }
        this.size = size;
    }

    /**
     * Creates an icon of the standard size.
     *
     * @param shape the glyph
     */
    VectorIcon(IconShape shape) {
        this(shape, Theme.ICON_SIZE);
    }

    /**
     * Returns the glyph.
     *
     * @return the shape
     */
    IconShape shape() {
        return shape;
    }

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            double scale = size / IconShape.GRID;
            g2.translate(x, y);
            g2.scale(scale, scale);
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            g2.setStroke(new BasicStroke((float) (1 / scale), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(c.getForeground());
            shape.draw(g2);
        } finally {
            g2.dispose();
        }
    }

    @Override
    public int getIconWidth() {
        return size;
    }

    @Override
    public int getIconHeight() {
        return size;
    }
}
