package hu.training.calculator.core;

import hu.training.calculator.core.EngineState.Phase;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * The arithmetic core of the calculator, following the immediate-execution rules of the
 * Windows Standard calculator.
 *
 * <ul>
 *   <li>Operators chain without precedence: {@code 2 + 3 ×} shows {@code 5}.</li>
 *   <li>Pressing another operator straight away replaces the pending one.</li>
 *   <li>Equals without a right operand reuses the left one: {@code 5 + =} gives {@code 10}.</li>
 *   <li>Repeated equals repeats the last operation: {@code 2 + 3 = =} gives {@code 8}.</li>
 *   <li>Unary operations apply to the shown value and are written into the expression line.</li>
 * </ul>
 *
 * <p>The engine is the originator of the Memento pattern: {@link #saveState()} and
 * {@link #restoreState(EngineState)} capture and reinstate its full state.
 */
public final class CalculatorEngine {

    private static final String ZERO_ENTRY = "0";
    private static final char POINT = '.';
    private static final String MINUS = "-";

    private final NumberFormatter formatter;

    private Phase phase;
    private String entry;
    private BigDecimal value;
    private String operandExpression;
    private BigDecimal accumulator;
    private BinaryOperation pending;
    private BinaryOperation lastOperation;
    private BigDecimal lastOperand;
    private String frozenExpression;
    private ErrorKind error;

    /**
     * Creates an engine showing zero.
     *
     * @param formatter formats numbers written into the display and the expression line
     */
    public CalculatorEngine(NumberFormatter formatter) {
        this.formatter = Objects.requireNonNull(formatter, "formatter");
        reset();
    }

    /**
     * Types a digit.
     *
     * @param digit the digit, from 0 to 9
     * @throws IllegalArgumentException if the digit is out of range
     */
    public void inputDigit(int digit) {
        if (digit < 0 || digit > 9) {
            throw new IllegalArgumentException("Not a decimal digit: " + digit);
        }
        beginEntry();
        if (significantDigits() >= NumberFormatter.MAX_DIGITS) {
            return;
        }
        entry = ZERO_ENTRY.equals(entry) ? Integer.toString(digit) : entry + digit;
        value = new BigDecimal(entry);
    }

    /**
     * Types the decimal separator; ignored if the number already has one.
     */
    public void inputDecimalPoint() {
        beginEntry();
        if (entry.indexOf(POINT) < 0) {
            entry = entry + POINT;
        }
    }

    /**
     * Deletes the last typed character. After equals it clears the expression line; on an
     * error it clears everything.
     */
    public void backspace() {
        switch (phase) {
            case ERROR -> reset();
            case RESULT -> frozenExpression = "";
            case ENTERING -> {
                String shortened = entry.substring(0, entry.length() - 1);
                entry = shortened.isEmpty() || MINUS.equals(shortened) || "-0".equals(shortened)
                        ? ZERO_ENTRY
                        : shortened;
                value = new BigDecimal(entry);
            }
            default -> {
                // A computed operand cannot be edited digit by digit.
            }
        }
    }

    /**
     * Clears the current entry (CE), keeping any pending operation. After equals or an error it
     * clears everything.
     */
    public void clearEntry() {
        if (phase == Phase.ERROR || phase == Phase.RESULT) {
            reset();
        } else {
            startEntry();
        }
    }

    /**
     * Clears everything (C). Memory and history are not part of the engine and are kept.
     */
    public void clear() {
        reset();
    }

    /**
     * Presses a binary operator, completing any pending operation first.
     *
     * @param operation the operation
     */
    public void applyBinary(BinaryOperation operation) {
        Objects.requireNonNull(operation, "operation");
        if (phase == Phase.ERROR) {
            return;
        }
        if (phase == Phase.AFTER_OPERATOR) {
            pending = operation;
            return;
        }
        String expression = pendingPrefix() + operandText() + ' ' + operation.symbol();
        Supplier<BigDecimal> left = pending == null ? () -> value : () -> pending.apply(accumulator, value);
        compute(left, expression).ifPresent(result -> {
            accumulator = result;
            value = result;
            pending = operation;
            operandExpression = null;
            phase = Phase.AFTER_OPERATOR;
        });
    }

    /**
     * Applies a unary operation to the shown value. Negating a number being typed changes its
     * sign in place.
     *
     * @param operation the operation
     */
    public void applyUnary(UnaryOperation operation) {
        Objects.requireNonNull(operation, "operation");
        if (phase == Phase.ERROR) {
            return;
        }
        if (operation == UnaryOperation.NEGATE && phase == Phase.ENTERING) {
            negateEntry();
            return;
        }
        String described = operation.describe(operandText());
        compute(() -> operation.apply(value), pendingPrefix() + described).ifPresent(result -> {
            value = result;
            operandExpression = described;
            phase = Phase.OPERAND;
        });
    }

    /**
     * Presses the percent key. With a pending addition or subtraction the shown value becomes
     * that percentage of the left operand; with multiplication or division it is divided by one
     * hundred; without a pending operation it becomes zero.
     */
    public void percent() {
        if (phase == Phase.ERROR) {
            return;
        }
        BinaryOperation operation = pending;
        Supplier<BigDecimal> percentage = operation == null
                ? () -> BigDecimal.ZERO
                : () -> operation.percent(accumulator, value);
        compute(percentage, pendingPrefix() + operandText() + '%').ifPresent(result -> {
            value = result;
            operandExpression = formatter.format(result);
            phase = Phase.OPERAND;
        });
    }

    /**
     * Presses equals.
     *
     * @return the completed calculation, or empty if no operation was carried out
     */
    public Optional<Calculation> evaluate() {
        if (phase == Phase.ERROR) {
            reset();
            return Optional.empty();
        }
        BinaryOperation operation;
        BigDecimal left;
        BigDecimal right;
        String leftText;
        String rightText;
        if (pending != null) {
            operation = pending;
            left = accumulator;
            leftText = formatter.format(accumulator);
            boolean rightMissing = phase == Phase.AFTER_OPERATOR;
            right = rightMissing ? accumulator : value;
            rightText = rightMissing ? leftText : operandText();
        } else if (lastOperation != null) {
            operation = lastOperation;
            left = value;
            leftText = operandText();
            right = lastOperand;
            rightText = formatter.format(lastOperand);
        } else {
            showResult(operandText() + " =");
            return Optional.empty();
        }
        String expression = leftText + ' ' + operation.symbol() + ' ' + rightText + " =";
        return compute(() -> operation.apply(left, right), expression).map(result -> {
            value = result;
            accumulator = null;
            pending = null;
            lastOperation = operation;
            lastOperand = right;
            showResult(expression);
            return new Calculation(expression, result);
        });
    }

    /**
     * Shows a value taken from memory or history as the current operand.
     *
     * @param recalled the value
     */
    public void recall(BigDecimal recalled) {
        Objects.requireNonNull(recalled, "recalled");
        if (phase == Phase.ERROR) {
            reset();
        }
        value = recalled;
        operandExpression = null;
        phase = Phase.OPERAND;
    }

    /**
     * Shows an error that arose outside the engine, such as a memory overflow, keeping the current
     * expression line.
     *
     * @param kind the kind of error
     */
    public void signalError(ErrorKind kind) {
        Objects.requireNonNull(kind, "kind");
        fail(kind, expressionText());
    }

    /**
     * Ends the number being typed, so the next digit starts a new one. Used after memory
     * operations.
     */
    public void commitEntry() {
        if (phase == Phase.ENTERING) {
            phase = Phase.OPERAND;
        }
    }

    /**
     * Returns the value on the display.
     *
     * @return the current value; zero while an error is shown
     */
    public BigDecimal currentValue() {
        return value;
    }

    /**
     * Tells whether an error is shown.
     *
     * @return {@code true} if an error is shown
     */
    public boolean isError() {
        return phase == Phase.ERROR;
    }

    /**
     * Returns the text of the main display.
     *
     * @return the number, as typed or formatted, or the error message
     */
    public String displayText() {
        return switch (phase) {
            case ERROR -> error.message();
            case ENTERING -> formatter.formatEntry(entry);
            default -> formatter.format(value);
        };
    }

    /**
     * Returns the text of the expression line above the display.
     *
     * @return the expression, such as {@code 5 + sqr(3)}; empty if there is none
     */
    public String expressionText() {
        return switch (phase) {
            case RESULT, ERROR -> frozenExpression;
            default -> (pendingPrefix() + Objects.requireNonNullElse(operandExpression, "")).strip();
        };
    }

    /**
     * Captures the full state of the engine.
     *
     * @return the memento
     */
    public EngineState saveState() {
        return new EngineState(phase, entry, value, operandExpression, accumulator, pending,
                lastOperation, lastOperand, frozenExpression, error);
    }

    /**
     * Reinstates a state captured by {@link #saveState()}.
     *
     * @param state the memento
     */
    public void restoreState(EngineState state) {
        Objects.requireNonNull(state, "state");
        phase = state.phase();
        entry = state.entry();
        value = state.value();
        operandExpression = state.operandExpression();
        accumulator = state.accumulator();
        pending = state.pending();
        lastOperation = state.lastOperation();
        lastOperand = state.lastOperand();
        frozenExpression = state.frozenExpression();
        error = state.error();
    }

    private void reset() {
        startEntry();
        accumulator = null;
        pending = null;
        lastOperation = null;
        lastOperand = null;
        frozenExpression = "";
        error = null;
    }

    private void startEntry() {
        phase = Phase.ENTERING;
        entry = ZERO_ENTRY;
        value = BigDecimal.ZERO;
        operandExpression = null;
    }

    private void beginEntry() {
        if (phase == Phase.ERROR) {
            reset();
        } else if (phase != Phase.ENTERING) {
            startEntry();
        }
    }

    private void negateEntry() {
        // Zero is never given a sign, but a sign left over from editing ("-0.") can be removed.
        if (value.signum() == 0 && !entry.startsWith(MINUS)) {
            return;
        }
        entry = entry.startsWith(MINUS) ? entry.substring(1) : MINUS + entry;
        value = value.negate();
    }

    private int significantDigits() {
        String unsigned = entry.startsWith(MINUS) ? entry.substring(1) : entry;
        long digits = unsigned.chars().filter(Character::isDigit).count();
        return (int) (unsigned.startsWith("0.") ? digits - 1 : digits);
    }

    private void showResult(String expression) {
        frozenExpression = expression;
        operandExpression = null;
        phase = Phase.RESULT;
    }

    private void fail(ErrorKind kind, String expression) {
        reset();
        phase = Phase.ERROR;
        error = kind;
        frozenExpression = expression;
    }

    private Optional<BigDecimal> compute(Supplier<BigDecimal> computation, String expressionOnError) {
        try {
            return Optional.of(computation.get());
        } catch (CalculationException e) {
            fail(e.kind(), expressionOnError);
            return Optional.empty();
        }
    }

    private String pendingPrefix() {
        return pending == null ? "" : formatter.format(accumulator) + ' ' + pending.symbol() + ' ';
    }

    private String operandText() {
        return operandExpression == null ? formatter.format(value) : operandExpression;
    }
}
