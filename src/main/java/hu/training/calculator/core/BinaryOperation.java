package hu.training.calculator.core;

import java.math.BigDecimal;

/**
 * The four arithmetic operations, each a strategy for combining two operands.
 *
 * <p>{@link #apply} is a template method: it delegates to the operation-specific
 * {@link #compute} step and then normalizes the result to the shared numeric policy.
 */
public enum BinaryOperation {

    /** Addition. */
    ADD("+", true) {
        @Override
        BigDecimal compute(BigDecimal left, BigDecimal right) {
            return left.add(right, Arithmetic.CONTEXT);
        }
    },

    /** Subtraction. */
    SUBTRACT("\u2212", true) {
        @Override
        BigDecimal compute(BigDecimal left, BigDecimal right) {
            return left.subtract(right, Arithmetic.CONTEXT);
        }
    },

    /** Multiplication. */
    MULTIPLY("\u00D7", false) {
        @Override
        BigDecimal compute(BigDecimal left, BigDecimal right) {
            return left.multiply(right, Arithmetic.CONTEXT);
        }
    },

    /** Division. */
    DIVIDE("\u00F7", false) {
        @Override
        BigDecimal compute(BigDecimal left, BigDecimal right) {
            if (right.signum() == 0) {
                throw new CalculationException(
                        left.signum() == 0 ? ErrorKind.UNDEFINED_RESULT : ErrorKind.DIVIDE_BY_ZERO);
            }
            return left.divide(right, Arithmetic.CONTEXT);
        }
    };

    private final String symbol;
    private final boolean percentOfLeft;

    BinaryOperation(String symbol, boolean percentOfLeft) {
        this.symbol = symbol;
        this.percentOfLeft = percentOfLeft;
    }

    /**
     * Returns the symbol shown in the expression line.
     *
     * @return the operator symbol
     */
    public String symbol() {
        return symbol;
    }

    /**
     * Applies the operation.
     *
     * @param left  the left operand
     * @param right the right operand
     * @return the normalized result
     * @throws CalculationException if the result is undefined or out of range
     */
    public BigDecimal apply(BigDecimal left, BigDecimal right) {
        return Arithmetic.normalize(compute(left, right));
    }

    /**
     * Resolves the percent key for this pending operation.
     *
     * <p>For addition and subtraction the percentage is taken of the left operand
     * ({@code 200 + 10 %} gives {@code 20}); for multiplication and division the right operand is
     * simply divided by one hundred ({@code 200 × 10 %} gives {@code 0.1}).
     *
     * @param left  the left operand
     * @param right the value the percent key was pressed on
     * @return the right operand to use
     */
    public BigDecimal percent(BigDecimal left, BigDecimal right) {
        BigDecimal fraction = Arithmetic.percent(right);
        return percentOfLeft ? Arithmetic.normalize(left.multiply(fraction, Arithmetic.CONTEXT)) : fraction;
    }

    abstract BigDecimal compute(BigDecimal left, BigDecimal right);
}
