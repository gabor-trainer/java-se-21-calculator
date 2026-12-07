package hu.training.calculator.ui;

import java.awt.Color;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.util.Collection;
import java.util.List;
import java.util.Set;

/**
 * The design tokens of the light theme, modelled on the Windows 11 calculator: colours, fonts,
 * metrics and timings. Sizes are in logical pixels; Java2D scales them on high-resolution
 * displays.
 */
final class Theme {

    // ---- Text colours ----

    /** Primary text. */
    static final Color TEXT = new Color(0x1A1A1A);
    /** Secondary text, such as the expression line. */
    static final Color TEXT_SECONDARY = new Color(0x606060);
    /** Text of disabled controls. */
    static final Color TEXT_DISABLED = new Color(0x9B9B9B);
    /** Text of a pressed control. */
    static final Color TEXT_PRESSED = new Color(0x5F5F5F);
    /** Text on the accent colour. */
    static final Color TEXT_ON_ACCENT = Color.WHITE;
    /** Text on the pressed accent colour. */
    static final Color TEXT_ON_ACCENT_PRESSED = new Color(0xC2DADE);

    // ---- Surfaces ----

    /** The window background. */
    static final Color BACKGROUND = new Color(0xF3F3F3);
    /** The background of the history, memory and menu flyouts. */
    static final Color FLYOUT_BACKGROUND = new Color(0xF9F9F9);
    /** The border of keys and flyouts. */
    static final Color BORDER = new Color(0xE5E5E5);
    /** The darker bottom edge of keys, which gives them a slight elevation. */
    static final Color BORDER_BOTTOM = new Color(0xCCCCCC);
    /** Nothing painted. */
    static final Color TRANSPARENT = new Color(0, true);

    // ---- Key fills ----

    /** Digit keys at rest. */
    static final Color DIGIT_KEY = Color.WHITE;
    /** Digit keys under the mouse. */
    static final Color DIGIT_KEY_HOVER = new Color(0xF6F6F6);
    /** Digit keys while pressed. */
    static final Color DIGIT_KEY_PRESSED = new Color(0xF0F0F0);
    /** Function and operator keys at rest. */
    static final Color FUNCTION_KEY = new Color(0xF9F9F9);
    /** Function and operator keys under the mouse. */
    static final Color FUNCTION_KEY_HOVER = new Color(0xF0F0F0);
    /** Function and operator keys while pressed. */
    static final Color FUNCTION_KEY_PRESSED = new Color(0xEBEBEB);
    /** The accent colour of the equals key. */
    static final Color ACCENT = new Color(0x1D6978);
    /** The accent colour under the mouse. */
    static final Color ACCENT_HOVER = new Color(0x2B7886);
    /** The accent colour while pressed. */
    static final Color ACCENT_PRESSED = new Color(0x3A8592);
    /** The accent key when disabled. */
    static final Color ACCENT_DISABLED = new Color(0xBFBFBF);
    /** Borderless buttons under the mouse: a faint shade of the surface below. */
    static final Color FLAT_HOVER = new Color(0x0F000000, true);
    /** Borderless buttons while pressed. */
    static final Color FLAT_PRESSED = new Color(0x08000000, true);

    // ---- Text colours per button state ----

    /** Primary text on neutral buttons. */
    static final StateColors PRIMARY_TEXT = new StateColors(TEXT, TEXT, TEXT_PRESSED, TEXT_DISABLED);
    /** Secondary text on neutral buttons, such as shortcuts and history expressions. */
    static final StateColors SECONDARY_TEXT = new StateColors(TEXT_SECONDARY, TEXT_SECONDARY, TEXT_PRESSED,
            TEXT_DISABLED);
    /** Text on the accent key. */
    static final StateColors ACCENT_TEXT = new StateColors(TEXT_ON_ACCENT, TEXT_ON_ACCENT, TEXT_ON_ACCENT_PRESSED,
            TEXT_ON_ACCENT);

    // ---- Application icon ----

    /** The display of the application icon. */
    static final Color APP_ICON_SCREEN = new Color(0xE8F1F2);
    /** The keys of the application icon. */
    static final Color APP_ICON_KEY = Color.WHITE;
    /** The equals key of the application icon. */
    static final Color APP_ICON_ACCENT_KEY = new Color(0x8FD3DE);

    // ---- Window and layout metrics ----

    /** The width of the window content when it opens. */
    static final int CONTENT_WIDTH = 320;
    /** The height of the window content when it opens. */
    static final int CONTENT_HEIGHT = 470;
    /** The gap between keys. */
    static final int KEY_GAP = 2;
    /** The margin around the keypad and inside flyouts. */
    static final int MARGIN = 4;
    /** The width of the hairline border of keys and flyouts. */
    static final int BORDER_WIDTH = 1;
    /** The diameter of the rounded corners of keys and flyouts. */
    static final int CORNER_ARC = 8;
    /** The height of the header row. */
    static final int HEADER_HEIGHT = 46;
    /** The height of the display, between the header and the memory row. */
    static final int DISPLAY_HEIGHT = 93;
    /** The height of the memory row. */
    static final int MEMORY_ROW_HEIGHT = 30;
    /** The width of the header buttons. */
    static final int HEADER_BUTTON_WIDTH = 40;
    /** The height of the header buttons. */
    static final int HEADER_BUTTON_HEIGHT = 36;
    /** The gap between the title and the keep-on-top button. */
    static final int TITLE_GAP = 8;
    /** The space above the expression line. */
    static final int DISPLAY_TOP_PADDING = 6;
    /** The space below the main display value. */
    static final int DISPLAY_BOTTOM_PADDING = 9;
    /** The space left and right of the display text. */
    static final int DISPLAY_SIDE_PADDING = 12;

    // ---- Flyout metrics ----

    /** The padding around the text of an empty flyout. */
    static final int FLYOUT_PADDING = 12;
    /** The width of the bin button of a flyout. */
    static final int FLYOUT_BUTTON_WIDTH = 40;
    /** The height of the bin button of a flyout. */
    static final int FLYOUT_BUTTON_HEIGHT = 36;
    /** The vertical padding of a history or memory entry. */
    static final int LIST_ENTRY_VERTICAL_PADDING = 8;
    /** The horizontal padding of a history or memory entry. */
    static final int LIST_ENTRY_HORIZONTAL_PADDING = 12;
    /** The height of a menu item. */
    static final int MENU_ITEM_HEIGHT = 40;
    /** The horizontal padding of a menu item. */
    static final int MENU_ITEM_PADDING = 12;
    /** How far one scroll step moves a flyout list. */
    static final int SCROLL_UNIT_INCREMENT = 16;

    // ---- Icons ----

    /** The size of icons. */
    static final int ICON_SIZE = 16;
    /** The size of the chevron of the memory list button. */
    static final int CHEVRON_SIZE = 10;
    /** The gap between the M and the chevron of the memory list button. */
    static final int MEMORY_LIST_ICON_GAP = 1;

    // ---- Typography ----

    /** The size of the main display font before it is shrunk to fit. */
    static final float DISPLAY_FONT_SIZE = 46f;
    /** The smallest size the main display font is shrunk to. */
    static final float DISPLAY_MIN_FONT_SIZE = 12f;
    /** The size of the expression line font. */
    static final float EXPRESSION_FONT_SIZE = 14f;
    /** The size of the title font. */
    static final float TITLE_FONT_SIZE = 20f;
    /** The size of the keypad font. */
    static final float KEY_FONT_SIZE = 17f;
    /** The size of the memory row font. */
    static final float MEMORY_FONT_SIZE = 13f;
    /** The size of large values in the history and memory lists. */
    static final float LIST_VALUE_FONT_SIZE = 20f;
    /** The size of ordinary text in flyouts. */
    static final float BODY_FONT_SIZE = 14f;
    /** How much larger an italic variable is set than the text around it, matching its x-height. */
    static final float FORMULA_VARIABLE_SCALE = 1.1f;
    /** The size of superscripts and subscripts relative to the text around them. */
    static final float FORMULA_SCRIPT_SCALE = 0.62f;
    /** How far superscripts are raised, relative to the font size. */
    static final float FORMULA_SUPERSCRIPT_RISE = 0.38f;
    /** How far subscripts are lowered, relative to the font size. */
    static final float FORMULA_SUBSCRIPT_DROP = 0.12f;

    // ---- Timing ----

    /** How long a key looks pressed after its keyboard shortcut is used. */
    static final int KEY_PRESS_FEEDBACK_MILLIS = 100;

    private static final FontFace REGULAR;
    private static final FontFace SEMIBOLD;

    static {
        Set<String> installed = Set.of(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames());
        REGULAR = regularFace(installed);
        SEMIBOLD = semiboldFace(installed, REGULAR);
    }

    private Theme() {
    }

    /**
     * Chooses the regular text face: Segoe UI Variable or Segoe UI where installed, otherwise
     * the logical sans-serif font.
     *
     * @param installed the installed font families
     * @return the face
     */
    static FontFace regularFace(Collection<String> installed) {
        return FontFace.choose(installed, List.of(
                        new FontFace("Segoe UI Variable Display", Font.PLAIN),
                        new FontFace("Segoe UI Variable Text", Font.PLAIN),
                        new FontFace("Segoe UI", Font.PLAIN)),
                new FontFace(Font.SANS_SERIF, Font.PLAIN));
    }

    /**
     * Chooses the semibold face: a dedicated semibold family where installed, otherwise the
     * regular family in bold.
     *
     * @param installed the installed font families
     * @param regular   the regular face
     * @return the face
     */
    static FontFace semiboldFace(Collection<String> installed, FontFace regular) {
        return FontFace.choose(installed, List.of(
                        new FontFace("Segoe UI Variable Display Semibold", Font.PLAIN),
                        new FontFace("Segoe UI Semibold", Font.PLAIN)),
                new FontFace(regular.family(), Font.BOLD));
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
     * Returns the semibold text font used for the title, the display and list values.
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

    /**
     * Returns the keypad font, used for key labels and the formulas drawn on keys.
     *
     * @return the font
     */
    static Font keyFont() {
        return regular(KEY_FONT_SIZE);
    }

    /**
     * Returns the font of the memory row.
     *
     * @return the font
     */
    static Font memoryFont() {
        return regular(MEMORY_FONT_SIZE);
    }
}
