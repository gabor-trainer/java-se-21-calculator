package hu.training.calculator.ui;

/**
 * What the lower part of the window shows: the keypad or one of the flyouts that cover it.
 */
enum Overlay {

    /** The keypad, no flyout. */
    NONE,
    /** The history list. */
    HISTORY,
    /** The memory list. */
    MEMORY,
    /** The navigation menu with undo and redo. */
    MENU
}
