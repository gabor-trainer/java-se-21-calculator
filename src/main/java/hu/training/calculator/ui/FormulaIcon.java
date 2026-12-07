package hu.training.calculator.ui;

import java.awt.Component;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.font.FontRenderContext;
import java.awt.font.LineMetrics;
import java.util.List;
import java.util.Objects;
import javax.swing.Icon;

/**
 * A small mathematical label, such as {@code x²} or {@code ¹/x}, set from runs of text that may
 * be raised, lowered or italic. It paints in the foreground colour of its component, so unlike
 * HTML text it greys out exactly like the other keys when disabled.
 */
final class FormulaIcon implements Icon {

    private static final FontRenderContext CONTEXT = new FontRenderContext(null, true, true);
    private static final float SCRIPT_SCALE = 0.62f;
    private static final float SUPERSCRIPT_RISE = 0.38f;
    private static final float SUBSCRIPT_DROP = 0.12f;

    /**
     * A piece of text with its font and vertical offset.
     *
     * @param text the text
     * @param font the font
     * @param rise how far the baseline is raised, in pixels; negative lowers it
     */
    record Run(String text, Font font, float rise) {

        /**
         * Validates the components.
         *
         * @param text the text
         * @param font the font
         * @param rise the baseline offset
         */
        Run {
            Objects.requireNonNull(text, "text");
            Objects.requireNonNull(font, "font");
        }

        float width() {
            return (float) font.getStringBounds(text, CONTEXT).getWidth();
        }
    }

    private final List<Run> runs;
    private final int width;
    private final int height;
    private final float ascent;

    /**
     * Creates a formula.
     *
     * @param base the font whose line height the formula takes
     * @param runs the pieces of text, from left to right
     */
    FormulaIcon(Font base, List<Run> runs) {
        this.runs = List.copyOf(runs);
        LineMetrics metrics = base.getLineMetrics("0", CONTEXT);
        this.ascent = metrics.getAscent();
        this.height = (int) Math.ceil(metrics.getAscent() + metrics.getDescent());
        this.width = (int) Math.ceil(this.runs.stream().map(Run::width).reduce(0f, Float::sum));
    }

    /**
     * Creates a run of normal text.
     *
     * @param text the text
     * @param size the font size
     * @return the run
     */
    static Run normal(String text, float size) {
        return new Run(text, Theme.regular(size), 0);
    }

    /**
     * Creates a run of italic serif text, as mathematical variables are written.
     *
     * @param text the text
     * @param size the font size
     * @return the run
     */
    static Run variable(String text, float size) {
        return new Run(text, Theme.variable(size * 1.1f), 0);
    }

    /**
     * Creates a run of raised, smaller text.
     *
     * @param text the text
     * @param size the font size of the surrounding text
     * @return the run
     */
    static Run superscript(String text, float size) {
        return new Run(text, Theme.regular(size * SCRIPT_SCALE), size * SUPERSCRIPT_RISE);
    }

    /**
     * Creates a run of lowered, smaller text.
     *
     * @param text the text
     * @param size the font size of the surrounding text
     * @return the run
     */
    static Run subscript(String text, float size) {
        return new Run(text, Theme.regular(size * SCRIPT_SCALE), -size * SUBSCRIPT_DROP);
    }

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
            g2.setColor(c.getForeground());
            float left = x;
            float baseline = y + ascent;
            for (Run run : runs) {
                g2.setFont(run.font());
                g2.drawString(run.text(), left, baseline - run.rise());
                left += run.width();
            }
        } finally {
            g2.dispose();
        }
    }

    @Override
    public int getIconWidth() {
        return width;
    }

    @Override
    public int getIconHeight() {
        return height;
    }
}
