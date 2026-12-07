package hu.training.calculator.ui;

import hu.training.calculator.command.Command;

import java.util.List;
import java.util.Objects;
import javax.swing.Icon;
import javax.swing.KeyStroke;

/**
 * The declaration of a key: one row of the keypad table the {@link KeypadFactory} builds the
 * buttons from.
 *
 * @param name       the component name, unique in the window
 * @param text       the label, empty for keys showing an icon
 * @param icon       the icon, or {@code null} for keys showing text
 * @param command    the command the key executes
 * @param style      the look
 * @param policy     when the key is enabled
 * @param toolTip    the tool tip, or {@code null} for none
 * @param keyStrokes the keyboard shortcuts that press the key
 */
record KeySpec(String name, String text, Icon icon, Command command, ButtonStyle style, EnablePolicy policy,
               String toolTip, List<KeyStroke> keyStrokes) {

    /**
     * Validates the components and makes the key stroke list immutable.
     *
     * @param name       the component name
     * @param text       the label
     * @param icon       the icon
     * @param command    the command
     * @param style      the look
     * @param policy     when the key is enabled
     * @param toolTip    the tool tip
     * @param keyStrokes the keyboard shortcuts
     */
    KeySpec {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(text, "text");
        Objects.requireNonNull(command, "command");
        Objects.requireNonNull(style, "style");
        Objects.requireNonNull(policy, "policy");
        keyStrokes = List.copyOf(keyStrokes);
    }
}
