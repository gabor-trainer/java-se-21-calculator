package hu.training.calculator.ui;

import hu.training.calculator.command.Command;

import java.util.List;
import java.util.Objects;
import javax.swing.Icon;

/**
 * The declaration of a key: one row of the keypad table the {@link KeypadFactory} builds the
 * buttons from.
 *
 * @param name        the component name, unique in the window
 * @param text        the label, empty for keys showing an icon
 * @param icon        the icon, or {@code null} for keys showing text
 * @param command     the command the key executes
 * @param style       the look
 * @param policy      when the key is enabled
 * @param description what the key does, such as {@code Clear entry}; {@code null} for keys whose
 *                    label says it all, such as digits
 * @param shortcuts   the keyboard shortcuts that press the key, the first one shown in the tool tip
 */
record KeySpec(String name, String text, Icon icon, Command command, ButtonStyle style, EnablePolicy policy,
               String description, List<Shortcut> shortcuts) {

    /**
     * Validates the components and makes the shortcut list immutable.
     *
     * @param name        the component name
     * @param text        the label
     * @param icon        the icon
     * @param command     the command
     * @param style       the look
     * @param policy      when the key is enabled
     * @param description what the key does
     * @param shortcuts   the keyboard shortcuts
     */
    KeySpec {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(text, "text");
        Objects.requireNonNull(command, "command");
        Objects.requireNonNull(style, "style");
        Objects.requireNonNull(policy, "policy");
        shortcuts = List.copyOf(shortcuts);
    }

    /**
     * Returns the tool tip: the description with the first shortcut.
     *
     * @return the tool tip, or {@code null} for keys without a description
     */
    String toolTip() {
        if (description == null) {
            return null;
        }
        return shortcuts.isEmpty() ? description : shortcuts.get(0).describe(description);
    }

    /**
     * Returns the name screen readers announce: the description, or the label when the key has
     * none.
     *
     * @return the accessible name
     */
    String accessibleName() {
        return description == null ? text : description;
    }
}
