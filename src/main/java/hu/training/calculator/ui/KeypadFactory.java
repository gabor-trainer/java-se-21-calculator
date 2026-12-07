package hu.training.calculator.ui;

import hu.training.calculator.command.Command;

import java.awt.Font;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * Builds keys from their {@link KeySpec} declarations: the Factory of the keypad and the
 * memory row. Each key executes its command through the given executor when clicked.
 */
final class KeypadFactory {

    private final Consumer<Command> executor;

    /**
     * Creates a factory.
     *
     * @param executor executes the command of a clicked key, normally the controller
     */
    KeypadFactory(Consumer<Command> executor) {
        this.executor = Objects.requireNonNull(executor, "executor");
    }

    /**
     * Builds a key.
     *
     * @param spec the declaration
     * @param font the label font
     * @return the key
     */
    KeyButton create(KeySpec spec, Font font) {
        KeyButton button = new KeyButton(spec.style());
        button.setName(spec.name());
        button.setText(spec.text());
        button.setIcon(spec.icon());
        button.setFont(font);
        button.setToolTipText(spec.toolTip());
        button.getAccessibleContext().setAccessibleName(spec.accessibleName());
        button.addActionListener(event -> executor.accept(spec.command()));
        return button;
    }

    /**
     * Builds a group of keys.
     *
     * @param specs the declarations
     * @param font  the label font
     * @return the keys with their declarations
     */
    KeyGroup createGroup(List<KeySpec> specs, Font font) {
        return new KeyGroup(specs.stream().map(spec -> new KeyGroup.Key(spec, create(spec, font))).toList());
    }
}
