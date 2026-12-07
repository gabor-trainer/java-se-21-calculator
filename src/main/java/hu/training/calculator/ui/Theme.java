package hu.training.calculator.ui;

import java.awt.Color;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.util.List;
import java.util.Set;

/**
 * The colours, fonts and metrics of the light theme, modelled on the Windows 11 calculator.
 * Sizes are in logical pixels; Java2D scales them on high-resolution displays.
 */
final class Theme {

    /** The window background. */
    static final Color BACKGROUND = new Color(0xF3F3F3);
    /** Primary text. */
    static final Color TEXT = new Color(0x1A1A1A);
    /** Secondary text, such as the expression line. */
    static final Color TEXT_SECONDARY = new Color(0x606060);
    /** Text of disabled controls. */
    static final Color TEXT_DISABLED = new Color(0x9B9B9B);
    /** Text of a pressed key. */
    static final Color TEXT_PRESSED = new Color(0x5F5F5F);
    /** Text on the accent colour. */
    static final Color TEXT_ON_ACCENT = Color.WHITE;
    /** Text on the pressed accent colour. */
    static final Color TEXT_ON_ACCENT_PRESSED = new Color(0xC2DADE);
    /** The border of keys and panels. */
    static final Color BORDER = new Color(0xE5E5E5);
    /** The darker bottom edge of keys, which gives them a slight elevation. */
    static final Color BORDER_BOTTOM = new Color(0xCCCCCC);
    /** The background of the history, memory and menu panels. */
    static final Color OVERLAY_BACKGROUND = new Color(0xF9F9F9);
    /** Nothing painted. */
    static final Color TRANSPARENT = new Color(0, true);

    /** The gap between keys. */
    static final int KEY_GAP = 2;
    /** The margin around the keypad. */
    static final int MARGIN = 4;
    /** The diameter of the rounded key corners. */
    static final int CORNER_ARC = 8;
    /** The height of the header row. */
    static final int HEADER_HEIGHT = 46;
    /** The height of the display, between the header and the memory row. */
    static final int DISPLAY_HEIGHT = 93;
    /** The height of the memory row. */
    static final int MEMORY_ROW_HEIGHT = 30;
    /** The size of the header buttons. */
    static final int HEADER_BUTTON_WIDTH = 40;
    /** The height of the header buttons. */
    static final int HEADER_BUTTON_HEIGHT = 36;
    /** The size of icons. */
    static final int ICON_SIZE = 16;
    /** The horizontal padding of the display. */
    static final int DISPLAY_PADDING = 12;

    /** The size of the main display font before it is shrunk to fit. */
    static final float DISPLAY_FONT_SIZE = 46f;
    /** The smallest size the main display font is shrunk to. */
    static final float DISPLAY_MIN_FONT_SIZE = 12f;
    /** The size of the expression line font. */
    static final float EXPRESSION_FONT_SIZE = 14f;
    /** The size of the title font. */
    static final float TITLE_FONT_SIZE = 20f;
    /** The size of the key font. */
    static final float KEY_FONT_SIZE = 17f;
    /** The size of the memory row font. */
    static final float MEMORY_FONT_SIZE = 13f;
    /** The size of large values in the history and memory lists. */
    static final float LIST_VALUE_FONT_SIZE = 20f;
    /** The size of ordinary text in panels. */
    static final float BODY_FONT_SIZE = 14f;

    private static final FontFace REGULAR;
    private static final FontFace SEMIBOLD;

    static {
        Set<String> installed = Set.of(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames());
        REGULAR = FontFace.choose(installed, List.of(
                        new FontFace("Segoe UI Variable Display", Font.PLAIN),
                        new FontFace("Segoe UI Variable Text", Font.PLAIN),
                        new FontFace("Segoe UI", Font.PLAIN)),
                new FontFace(Font.SANS_SERIF, Font.PLAIN));
        SEMIBOLD = FontFace.choose(installed, List.of(
                        new FontFace("Segoe UI Variable Display Semibold", Font.PLAIN),
                        new FontFace("Segoe UI Semibold", Font.PLAIN)),
                new FontFace(REGULAR.family(), Font.BOLD));
    }

    private Theme() {
    }

    /**
     * Returns the regular text font.
     *
     * @param size the size in points
     * @return the font
     */
    static Font regular(float size) {
        return REGULAR.font(size);
    }

    /**
     * Returns the semibold text font used for the title and the display.
     *
     * @param size the size in points
     * @return the font
     */
    static Font semibold(float size) {
        return SEMIBOLD.font(size);
    }

    /**
     * Returns the italic serif font of mathematical variables, such as the x of {@code x²}.
     *
     * @param size the size in points
     * @return the font
     */
    static Font variable(float size) {
        return new Font(Font.SERIF, Font.ITALIC, 1).deriveFont(size);
    }
}
