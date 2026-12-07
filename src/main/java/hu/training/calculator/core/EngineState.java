package hu.training.calculator.core;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * An immutable snapshot of a {@link CalculatorEngine}: the memento of the Memento pattern.
 * Only the engine interprets its contents; the constructor rejects inconsistent states so that a
 * restored state is always one the engine could have reached.
 *
 * @param phase             the input phase
 * @param entry             the digits being typed, with {@code '.'} as decimal point
 * @param value             the value on the display
 * @param operandExpression how the current operand is written, or {@code null} if it is a plain number
 * @param accumulator       the left operand of the pending operation, or {@code null}
 * @param pending           the operation waiting for its right operand, or {@code null}
 * @param lastOperation     the operation repeated by a further equals, or {@code null}
 * @param lastOperand       the right operand repeated by a further equals, or {@code null}
 * @param frozenExpression  the expression shown after equals or an error
 * @param error             the error shown, or {@code null}
 */
public record EngineState(
        Phase phase,
        String entry,
        BigDecimal value,
        String operandExpression,
        BigDecimal accumulator,
        BinaryOperation pending,
        BinaryOperation lastOperation,
        BigDecimal lastOperand,
        String frozenExpression,
        ErrorKind error) {

    /**
     * Validates the state.
     *
     * @param phase             the input phase
     * @param entry             the digits being typed
     * @param value             the value on the display
     * @param operandExpression how the current operand is written
     * @param accumulator       the left operand of the pending operation
     * @param pending           the pending operation
     * @param lastOperation     the operation repeated by a further equals
     * @param lastOperand       the right operand repeated by a further equals
     * @param frozenExpression  the expression shown after equals or an error
     * @param error             the error shown
     * @throws IllegalArgumentException if the components contradict each other
     */
    public EngineState {
        Objects.requireNonNull(phase, "phase");
        Objects.requireNonNull(entry, "entry");
        Objects.requireNonNull(value, "value");
        Objects.requireNonNull(frozenExpression, "frozenExpression");
        requireThat((phase == Phase.ERROR) == (error != null), "An error is shown exactly in the ERROR phase");
        requireThat(pending == null || accumulator != null, "A pending operation needs its left operand");
        requireThat((lastOperation == null) == (lastOperand == null), "A repeatable operation needs its operand");
    }

    private static void requireThat(boolean condition, String message) {
        if (!condition) {
            throw new IllegalArgumentException(message);
        }
    }

    /**
     * The phases of input.
     */
    public enum Phase {
        /** Digits are being typed. */
        ENTERING,
        /** A computed operand is shown, such as the result of a unary operation or a recalled value. */
        OPERAND,
        /** A binary operator was just pressed and the right operand has not been started. */
        AFTER_OPERATOR,
        /** Equals was pressed and its result is shown. */
        RESULT,
        /** A calculation failed and its error is shown. */
        ERROR
    }
}
