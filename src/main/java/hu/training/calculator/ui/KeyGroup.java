package hu.training.calculator.ui;

import hu.training.calculator.controller.DisplayModel;

import java.util.List;
import java.util.Objects;
import javax.swing.ActionMap;
import javax.swing.InputMap;

/**
 * Keys built from declarations, which enable themselves from the view model and can be
 * pressed from the keyboard.
 */
final class KeyGroup {

    /**
     * A key and its declaration.
     *
     * @param spec   the declaration
     * @param button the key
     */
    record Key(KeySpec spec, KeyButton button) {

        /**
         * Validates the components.
         *
         * @param spec   the declaration
         * @param button the key
         */
        Key {
            Objects.requireNonNull(spec, "spec");
            Objects.requireNonNull(button, "button");
        }
    }

    private final List<Key> keys;

    /**
     * Creates a group.
     *
     * @param keys the keys, in layout order
     */
    KeyGroup(List<Key> keys) {
        this.keys = List.copyOf(keys);
    }

    /**
     * Returns the buttons, in layout order.
     *
     * @return the buttons
     */
    List<KeyButton> buttons() {
        return keys.stream().map(Key::button).toList();
    }

    /**
     * Enables each key according to its policy.
     *
     * @param model the current view model
     */
    void update(DisplayModel model) {
        keys.forEach(key -> key.button().setEnabled(key.spec().policy().isEnabled(model)));
    }

    /**
     * Binds the keyboard shortcuts of the keys. A shortcut presses its key through a
     * {@link KeyPress}, so it shows the press and does nothing while the key is disabled.
     *
     * @param inputMap  the input map to add the key strokes to
     * @param actionMap the action map to add the actions to
     */
    void bindKeys(InputMap inputMap, ActionMap actionMap) {
        for (Key key : keys) {
            String actionName = key.spec().name();
            actionMap.put(actionName, Actions.of(new KeyPress(key.button())));
            key.spec().shortcuts().forEach(shortcut -> inputMap.put(shortcut.keyStroke(), actionName));
        }
    }
}
