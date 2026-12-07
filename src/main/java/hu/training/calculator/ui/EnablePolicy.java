package hu.training.calculator.ui;

import hu.training.calculator.controller.DisplayModel;

import java.util.function.Predicate;

/**
 * When a key can be used, decided from the view model.
 */
enum EnablePolicy {

    /** Always usable: digits, clearing keys and equals, which recover from an error. */
    ALWAYS(model -> true),

    /** Usable unless an error is shown: operations and memory changes. */
    NO_ERROR(model -> !model.error()),

    /** Usable when memory holds a value and no error is shown: MC, MR and the memory list. */
    MEMORY(model -> !model.error() && model.memoryAvailable());

    private final Predicate<DisplayModel> rule;

    EnablePolicy(Predicate<DisplayModel> rule) {
        this.rule = rule;
    }

    /**
     * Tells whether the key is usable.
     *
     * @param model the current view model
     * @return {@code true} if the key should be enabled
     */
    boolean isEnabled(DisplayModel model) {
        return rule.test(model);
    }
}
