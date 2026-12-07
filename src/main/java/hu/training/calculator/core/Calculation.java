package hu.training.calculator.core;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * A completed calculation, as recorded in the history.
 *
 * @param expression the expression, such as {@code 5 + 3 =}
 * @param result     the result
 */
public record Calculation(String expression, BigDecimal result) {

    /**
     * Validates the components.
     *
     * @param expression the expression
     * @param result     the result
     */
    public Calculation {
        Objects.requireNonNull(expression, "expression");
        Objects.requireNonNull(result, "result");
    }
}
