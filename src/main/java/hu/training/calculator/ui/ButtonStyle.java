package hu.training.calculator.ui;

import java.awt.Color;

/**
 * The looks of keys: fill and text colours for each state, and the border colours.
 */
enum ButtonStyle {

    /** Digit keys: white. */
    DIGIT(new StateColors(Theme.DIGIT_KEY, Theme.DIGIT_KEY_HOVER, Theme.DIGIT_KEY_PRESSED, Theme.DIGIT_KEY),
            Theme.PRIMARY_TEXT, Theme.BORDER, Theme.BORDER_BOTTOM),

    /** Function and operator keys: very light grey. */
    FUNCTION(new StateColors(Theme.FUNCTION_KEY, Theme.FUNCTION_KEY_HOVER, Theme.FUNCTION_KEY_PRESSED,
                    Theme.FUNCTION_KEY),
            Theme.PRIMARY_TEXT, Theme.BORDER, Theme.BORDER_BOTTOM),

    /** The equals key: the accent colour, no border. */
    ACCENT(new StateColors(Theme.ACCENT, Theme.ACCENT_HOVER, Theme.ACCENT_PRESSED, Theme.ACCENT_DISABLED),
            Theme.ACCENT_TEXT, Theme.TRANSPARENT, Theme.TRANSPARENT),

    /** Borderless buttons, such as the memory row and the header: only a hover background. */
    FLAT(new StateColors(Theme.TRANSPARENT, Theme.FLAT_HOVER, Theme.FLAT_PRESSED, Theme.TRANSPARENT),
            Theme.PRIMARY_TEXT, Theme.TRANSPARENT, Theme.TRANSPARENT);

    private final StateColors background;
    private final StateColors foreground;
    private final Color border;
    private final Color bottomBorder;

    ButtonStyle(StateColors background, StateColors foreground, Color border, Color bottomBorder) {
        this.background = background;
        this.foreground = foreground;
        this.border = border;
        this.bottomBorder = bottomBorder;
    }

    /**
     * Returns the fill colours.
     *
     * @return the fill colour of each state
     */
    StateColors background() {
        return background;
    }

    /**
     * Returns the text and icon colours.
     *
     * @return the text colour of each state
     */
    StateColors foreground() {
        return foreground;
    }

    /**
     * Returns the border colour of the top and the sides.
     *
     * @return the border colour
     */
    Color border() {
        return border;
    }

    /**
     * Returns the border colour of the bottom edge.
     *
     * @return the bottom border colour
     */
    Color bottomBorder() {
        return bottomBorder;
    }
}
