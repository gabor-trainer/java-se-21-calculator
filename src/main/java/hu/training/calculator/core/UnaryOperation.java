package hu.training.calculator.core;

import java.math.BigDecimal;

/**
 * Operations on a single operand, each a strategy that also knows how it is written in the
 * expression line.
 */
public enum UnaryOperation {

    /** The reciprocal, {@code 1/x}. */
    RECIPROCAL("1/(%s)") {
        @Override
        BigDecimal compute(BigDecimal operand) {
            if (operand.signum() == 0) {
                throw new CalculationException(ErrorKind.DIVIDE_BY_ZERO);
            }
            return BigDecimal.ONE.divide(operand, Arithmetic.CONTEXT);
        }
    },

    /** The square, {@code x²}. */
    SQUARE("sqr(%s)") {
        @Override
        BigDecimal compute(BigDecimal operand) {
            return operand.multiply(operand, Arithmetic.CONTEXT);
        }
    },

    /** The square root, {@code √x}. */
    SQUARE_ROOT("\u221A(%s)") {
        @Override
        BigDecimal compute(BigDecimal operand) {
            if (operand.signum() < 0) {
                throw new CalculationException(ErrorKind.INVALID_INPUT);
            }
            return operand.sqrt(Arithmetic.CONTEXT);
        }
    },

    /** The sign change, {@code +/−}. */
    NEGATE("negate(%s)") {
        @Override
        BigDecimal compute(BigDecimal operand) {
            return operand.negate();
        }
    };

    private final String template;

    UnaryOperation(String template) {
        this.template = template;
    }

    /**
     * Applies the operation.
     *
     * @param operand the operand
     * @return the normalized result
     * @throws CalculationException if the result is undefined or out of range
     */
    public BigDecimal apply(BigDecimal operand) {
        return Arithmetic.normalize(compute(operand));
    }

    /**
     * Writes the operation applied to an operand, as shown in the expression line.
     *
     * @param operandText the operand as already written, such as {@code 9} or {@code sqr(3)}
     * @return the expression, such as {@code √(9)}
     */
    public String describe(String operandText) {
        return template.formatted(operandText);
    }

    abstract BigDecimal compute(BigDecimal operand);
}
