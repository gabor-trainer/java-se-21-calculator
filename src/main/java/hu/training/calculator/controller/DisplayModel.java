package hu.training.calculator.controller;

import java.util.List;
import java.util.Objects;

/**
 * Everything the view shows, already formatted: the view model of the MVC design.
 *
 * @param display    the main display text
 * @param expression the expression line above the display
 * @param error      whether an error is shown, which disables operation keys
 * @param memory     the memory values, the most recent first
 * @param history    the history, the most recent first
 * @param canUndo    whether undo is possible
 * @param canRedo    whether redo is possible
 */
public record DisplayModel(
        String display,
        String expression,
        boolean error,
        List<String> memory,
        List<HistoryItem> history,
        boolean canUndo,
        boolean canRedo) {

    /**
     * Validates the components and makes the lists immutable.
     *
     * @param display    the main display text
     * @param expression the expression line
     * @param error      whether an error is shown
     * @param memory     the memory values
     * @param history    the history
     * @param canUndo    whether undo is possible
     * @param canRedo    whether redo is possible
     */
    public DisplayModel {
        Objects.requireNonNull(display, "display");
        Objects.requireNonNull(expression, "expression");
        memory = List.copyOf(memory);
        history = List.copyOf(history);
    }

    /**
     * Tells whether memory holds a value, which enables MC, MR and the memory list.
     *
     * @return {@code true} if memory is not empty
     */
    public boolean memoryAvailable() {
        return !memory.isEmpty();
    }
}
