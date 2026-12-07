package hu.training.calculator.ui;

import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.util.Objects;
import javax.swing.KeyStroke;

/**
 * A keyboard shortcut: the key stroke that is bound, and the text that names it in tool tips
 * and menus. Being one value, the binding and its description cannot disagree.
 *
 * @param keyStroke the key stroke
 * @param text      how the shortcut is shown, such as {@code Ctrl+Z} or {@code %}
 */
record Shortcut(KeyStroke keyStroke, String text) {

    /**
     * Validates the components.
     *
     * @param keyStroke the key stroke
     * @param text      how the shortcut is shown
     */
    Shortcut {
        Objects.requireNonNull(keyStroke, "keyStroke");
        Objects.requireNonNull(text, "text");
    }

    /**
     * Creates a shortcut matching a typed character, whatever keys produce it, so it works with
     * the main keyboard, the numeric keypad and any keyboard layout.
     *
     * @param character the character
     * @return the shortcut
     */
    static Shortcut typed(char character) {
        return new Shortcut(KeyStroke.getKeyStroke(character), String.valueOf(character));
    }

    /**
     * Creates a shortcut for a key pressed alone, such as Delete.
     *
     * @param keyCode the virtual key code
     * @return the shortcut
     */
    static Shortcut key(int keyCode) {
        return pressed(keyCode, 0);
    }

    /**
     * Creates a shortcut for a key pressed with Ctrl.
     *
     * @param keyCode the virtual key code
     * @return the shortcut
     */
    static Shortcut ctrl(int keyCode) {
        return pressed(keyCode, InputEvent.CTRL_DOWN_MASK);
    }

    /**
     * Describes an action with this shortcut, as tool tips do.
     *
     * @param description what the action does
     * @return the description followed by the shortcut, such as {@code Clear entry (Delete)}
     */
    String describe(String description) {
        return description + " (" + text + ")";
    }

    private static Shortcut pressed(int keyCode, int modifiers) {
        String key = KeyEvent.getKeyText(keyCode);
        String text = modifiers == 0 ? key : InputEvent.getModifiersExText(modifiers) + "+" + key;
        return new Shortcut(KeyStroke.getKeyStroke(keyCode, modifiers), text);
    }
}
