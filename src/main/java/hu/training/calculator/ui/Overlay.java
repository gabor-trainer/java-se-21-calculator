package hu.training.calculator.ui;

import hu.training.calculator.controller.DisplayModel;

/**
 * What the lower part of the window shows: the keypad or one of the flyouts that cover it.
 * Each flyout can be open only while its content is available.
 */
enum Overlay {

    /** The keypad, no flyout. */
    NONE(EnablePolicy.ALWAYS),
    /** The history list. */
    HISTORY(EnablePolicy.ALWAYS),
    /** The memory list, available while memory holds a value and no error is shown. */
    MEMORY(EnablePolicy.MEMORY),
    /** The navigation menu with undo and redo. */
    MENU(EnablePolicy.ALWAYS);

    private final EnablePolicy availability;

    Overlay(EnablePolicy availability) {
        this.availability = availability;
    }

    /**
     * Tells whether this flyout can be shown.
     *
     * @param model the current view model
     * @return {@code true} if it can be open
     */
    boolean isAvailable(DisplayModel model) {
        return availability.isEnabled(model);
    }
}
