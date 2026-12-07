package hu.training.calculator.ui;

import java.awt.event.KeyEvent;

/**
 * The window-wide shortcuts that are not tied to a key: the declarative table of the panel
 * actions, in the same way as {@link KeySpecs} declares the keys.
 */
enum PanelShortcut {

    /** Undoes the last change. */
    UNDO("Undo", Shortcut.ctrl(KeyEvent.VK_Z)),

    /** Redoes the last undone change. */
    REDO("Redo", Shortcut.ctrl(KeyEvent.VK_Y)),

    /** Opens or closes the history flyout. */
    TOGGLE_HISTORY("History", Shortcut.ctrl(KeyEvent.VK_H));

    private final String description;
    private final Shortcut shortcut;

    PanelShortcut(String description, Shortcut shortcut) {
        this.description = description;
        this.shortcut = shortcut;
    }

    /**
     * Returns what the action does, used as menu label and accessible name.
     *
     * @return the description
     */
    String description() {
        return description;
    }

    /**
     * Returns the shortcut.
     *
     * @return the shortcut
     */
    Shortcut shortcut() {
        return shortcut;
    }

    /**
     * Returns the tool tip: the description with the shortcut.
     *
     * @return the tool tip
     */
    String toolTip() {
        return shortcut.describe(description);
    }
}
