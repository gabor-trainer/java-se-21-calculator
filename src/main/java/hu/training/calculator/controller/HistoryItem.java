package hu.training.calculator.controller;

import java.util.Objects;

/**
 * A history entry, formatted for display.
 *
 * @param expression the expression, such as {@code 5 + 3 =}
 * @param result     the result, such as {@code 8}
 */
public record HistoryItem(String expression, String result) {

    /**
     * Validates the components.
     *
     * @param expression the expression
     * @param result     the result
     */
    public HistoryItem {
        Objects.requireNonNull(expression, "expression");
        Objects.requireNonNull(result, "result");
    }
}
