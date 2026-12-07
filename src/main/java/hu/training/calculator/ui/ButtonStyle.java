package hu.training.calculator.ui;

import java.awt.Color;

/**
 * The looks of keys: fill and text colours for each state, and the border colours.
 */
enum ButtonStyle {

    /** Digit keys: white. */
    DIGIT(new StateColors(Color.WHITE, new Color(0xF6F6F6), new Color(0xF0F0F0), Color.WHITE),
            new StateColors(Theme.TEXT, Theme.TEXT, Theme.TEXT_PRESSED, Theme.TEXT_DISABLED),
            Theme.BORDER, Theme.BORDER_BOTTOM),

    /** Function and operator keys: very light grey. */
    FUNCTION(new StateColors(Theme.OVERLAY_BACKGROUND, new Color(0xF0F0F0), new Color(0xEBEBEB),
                    Theme.OVERLAY_BACKGROUND),
            new StateColors(Theme.TEXT, Theme.TEXT, Theme.TEXT_PRESSED, Theme.TEXT_DISABLED),
            Theme.BORDER, Theme.BORDER_BOTTOM),

    /** The equals key: the accent colour. */
    ACCENT(new StateColors(new Color(0x1D6978), new Color(0x2B7886), new Color(0x3A8592), new Color(0xBFBFBF)),
            new StateColors(Theme.TEXT_ON_ACCENT, Theme.TEXT_ON_ACCENT, Theme.TEXT_ON_ACCENT_PRESSED,
                    Theme.TEXT_ON_ACCENT),
            Theme.TRANSPARENT, Theme.TRANSPARENT),

    /** Borderless buttons, such as the memory row and the header: only a hover background. */
    FLAT(new StateColors(Theme.TRANSPARENT, new Color(0x0F000000, true), new Color(0x08000000, true),
                    Theme.TRANSPARENT),
            new StateColors(Theme.TEXT, Theme.TEXT, Theme.TEXT_PRESSED, Theme.TEXT_DISABLED),
            Theme.TRANSPARENT, Theme.TRANSPARENT);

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
