package hu.training.calculator.ui;

import java.awt.Font;
import java.awt.FontMetrics;
import java.util.function.Function;

/**
 * Fits text into a width, by shrinking the font or by dropping the start of the text.
 */
final class TextFit {

    /** Marks text whose start was dropped. */
    static final String ELLIPSIS = "\u2026";

    private TextFit() {
    }

    /**
     * Finds the largest font size, in whole points, at which the text fits.
     *
     * @param text    the text
     * @param font    the font at its largest size
     * @param minSize the smallest size allowed, used even if the text does not fit at it
     * @param width   the available width
     * @param metrics measures a font
     * @return the font to use
     */
    static Font shrink(String text, Font font, float minSize, int width, Function<Font, FontMetrics> metrics) {
        for (float size = font.getSize2D(); size > minSize; size--) {
            Font candidate = font.deriveFont(size);
            if (metrics.apply(candidate).stringWidth(text) <= width) {
                return candidate;
            }
        }
        return font.deriveFont(minSize);
    }

    /**
     * Drops characters from the start of the text, marking the cut with an ellipsis, until it
     * fits; the end of an expression is the part being worked on.
     *
     * @param text    the text
     * @param width   the available width
     * @param metrics the metrics of the font
     * @return the text, shortened if needed; empty text is returned unchanged
     */
    static String keepEnd(String text, int width, FontMetrics metrics) {
        if (text.isEmpty() || metrics.stringWidth(text) <= width) {
            return text;
        }
        String tail = text;
        while (!tail.isEmpty() && metrics.stringWidth(ELLIPSIS + tail) > width) {
            tail = tail.substring(1);
        }
        return ELLIPSIS + tail;
    }
}
