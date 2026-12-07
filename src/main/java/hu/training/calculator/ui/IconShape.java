package hu.training.calculator.ui;

import java.awt.Graphics2D;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;

/**
 * The vector glyphs of the user interface, each drawn on a 16 × 16 unit grid with lines of one
 * unit width: the strategies {@link VectorIcon} paints with.
 */
enum IconShape {

    /** Three horizontal lines: the navigation menu. */
    HAMBURGER {
        @Override
        void draw(Graphics2D g) {
            line(g, 1, 3.5, 15, 3.5);
            line(g, 1, 8, 15, 8);
            line(g, 1, 12.5, 15, 12.5);
        }
    },

    /** A clock with a counter-clockwise arrow: the history. */
    HISTORY {
        @Override
        void draw(Graphics2D g) {
            g.draw(new Arc2D.Double(0.75, 0.75, 14.5, 14.5, 150, 295, Arc2D.OPEN));
            polyline(g, 5, 1.2, 1.75, 1.2, 1.75, 4.4);
            polyline(g, 8, 4, 8, 8.5, 11, 8.5);
        }
    },

    /** A window with an arrow pointing to its small inner window: keep the window on top. */
    KEEP_ON_TOP {
        @Override
        void draw(Graphics2D g) {
            drawFrame(g);
            line(g, 1.5, 14.5, 7, 9);
            polyline(g, 2.5, 9, 7, 9, 7, 13.5);
        }
    },

    /** A window with an arrow pointing away from its small inner window: back to the normal window. */
    BACK_TO_WINDOW {
        @Override
        void draw(Graphics2D g) {
            drawFrame(g);
            line(g, 7, 9, 1.5, 14.5);
            polyline(g, 1.5, 10, 1.5, 14.5, 6, 14.5);
        }
    },

    /** A key cap with a cross: delete the last digit. */
    BACKSPACE {
        @Override
        void draw(Graphics2D g) {
            polyline(g, 15, 3.5, 5.5, 3.5, 1, 8, 5.5, 12.5, 15, 12.5, 15, 3.5);
            line(g, 8.5, 6, 12, 10);
            line(g, 12, 6, 8.5, 10);
        }
    },

    /** A waste bin: clear a list. */
    TRASH {
        @Override
        void draw(Graphics2D g) {
            line(g, 1.5, 3.5, 14.5, 3.5);
            polyline(g, 5.5, 3.5, 5.5, 1.5, 10.5, 1.5, 10.5, 3.5);
            polyline(g, 3, 3.5, 4, 14.5, 12, 14.5, 13, 3.5);
            line(g, 6.5, 6.5, 6.5, 11.5);
            line(g, 9.5, 6.5, 9.5, 11.5);
        }
    },

    /** A downward chevron: open a list. */
    CHEVRON_DOWN {
        @Override
        void draw(Graphics2D g) {
            polyline(g, 2.5, 5.5, 8, 11, 13.5, 5.5);
        }
    },

    /** The division sign. */
    DIVIDE {
        @Override
        void draw(Graphics2D g) {
            line(g, 1, 8, 15, 8);
            dot(g, 8, 4);
            dot(g, 8, 12);
        }
    },

    /** The multiplication sign. */
    MULTIPLY {
        @Override
        void draw(Graphics2D g) {
            line(g, 3, 3, 13, 13);
            line(g, 13, 3, 3, 13);
        }
    },

    /** The minus sign. */
    MINUS {
        @Override
        void draw(Graphics2D g) {
            line(g, 1, 8, 15, 8);
        }
    },

    /** The plus sign. */
    PLUS {
        @Override
        void draw(Graphics2D g) {
            line(g, 1, 8, 15, 8);
            line(g, 8, 1, 8, 15);
        }
    },

    /** The equals sign. */
    EQUALS {
        @Override
        void draw(Graphics2D g) {
            line(g, 1, 6, 15, 6);
            line(g, 1, 10, 15, 10);
        }
    };

    /** The size of the drawing grid. */
    static final double GRID = 16;

    private static final double DOT_DIAMETER = 2;

    /**
     * Draws the glyph with the stroke and colour already set on the graphics.
     *
     * @param g the graphics, scaled to the 16 × 16 unit grid
     */
    abstract void draw(Graphics2D g);

    private static void drawFrame(Graphics2D g) {
        polyline(g, 1.5, 7, 1.5, 1.5, 14.5, 1.5, 14.5, 14.5, 9.5, 14.5);
        polyline(g, 8.5, 1.5, 8.5, 7.5, 14.5, 7.5);
    }

    private static void line(Graphics2D g, double x1, double y1, double x2, double y2) {
        polyline(g, x1, y1, x2, y2);
    }

    private static void polyline(Graphics2D g, double... points) {
        Path2D.Double path = new Path2D.Double();
        path.moveTo(points[0], points[1]);
        for (int i = 2; i < points.length; i += 2) {
            path.lineTo(points[i], points[i + 1]);
        }
        g.draw(path);
    }

    private static void dot(Graphics2D g, double x, double y) {
        double radius = DOT_DIAMETER / 2;
        g.fill(new Ellipse2D.Double(x - radius, y - radius, DOT_DIAMETER, DOT_DIAMETER));
    }
}
