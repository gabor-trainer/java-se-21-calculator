package hu.training.calculator.core;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * The calculator model: a facade over the engine, the memory and the history, and the receiver
 * of every command. It is also the originator of the undo/redo mementos.
 */
public final class Calculator {

    private final NumberFormatter formatter;
    private final CalculatorEngine engine;
    private final Memory memory = new Memory();
    private final History history = new History();

    /**
     * Creates a calculator showing zero, with empty memory and history.
     *
     * @param formatter formats numbers for the display
     */
    public Calculator(NumberFormatter formatter) {
        this.formatter = Objects.requireNonNull(formatter, "formatter");
        this.engine = new CalculatorEngine(formatter);
    }

    /**
     * Returns the formatter used for every number this calculator shows.
     *
     * @return the formatter
     */
    public NumberFormatter formatter() {
        return formatter;
    }

    /**
     * Types a digit.
     *
     * @param digit the digit, from 0 to 9
     * @see CalculatorEngine#inputDigit(int)
     */
    public void inputDigit(int digit) {
        engine.inputDigit(digit);
    }

    /**
     * Types the decimal separator.
     *
     * @see CalculatorEngine#inputDecimalPoint()
     */
    public void inputDecimalPoint() {
        engine.inputDecimalPoint();
    }

    /**
     * Deletes the last typed character.
     *
     * @see CalculatorEngine#backspace()
     */
    public void backspace() {
        engine.backspace();
    }

    /**
     * Clears the current entry (CE).
     *
     * @see CalculatorEngine#clearEntry()
     */
    public void clearEntry() {
        engine.clearEntry();
    }

    /**
     * Clears the calculation (C). Memory and history are kept.
     *
     * @see CalculatorEngine#clear()
     */
    public void clear() {
        engine.clear();
    }

    /**
     * Presses a binary operator.
     *
     * @param operation the operation
     * @see CalculatorEngine#applyBinary(BinaryOperation)
     */
    public void applyBinary(BinaryOperation operation) {
        engine.applyBinary(operation);
    }

    /**
     * Applies a unary operation.
     *
     * @param operation the operation
     * @see CalculatorEngine#applyUnary(UnaryOperation)
     */
    public void applyUnary(UnaryOperation operation) {
        engine.applyUnary(operation);
    }

    /**
     * Presses the percent key.
     *
     * @see CalculatorEngine#percent()
     */
    public void percent() {
        engine.percent();
    }

    /**
     * Presses equals and records a completed calculation in the history.
     *
     * @see CalculatorEngine#evaluate()
     */
    public void evaluate() {
        engine.evaluate().ifPresent(history::add);
    }

    /**
     * Stores the shown value in a new memory slot (MS).
     */
    public void memoryStore() {
        withShownValue(memory::store);
    }

    /**
     * Adds the shown value to the most recent memory slot (M+). An overflow is shown as an error
     * and leaves the memory unchanged.
     */
    public void memoryAdd() {
        withShownValue(memory::add);
    }

    /**
     * Subtracts the shown value from the most recent memory slot (M−). An overflow is shown as an
     * error and leaves the memory unchanged.
     */
    public void memorySubtract() {
        withShownValue(memory::subtract);
    }

    /**
     * Recalls the most recent memory value (MR); does nothing if memory is empty.
     */
    public void memoryRecall() {
        memoryRecall(0);
    }

    /**
     * Recalls a memory value; does nothing if there is no value at that position.
     *
     * @param index the position, 0 being the most recent
     * @throws IndexOutOfBoundsException if the index is negative
     */
    public void memoryRecall(int index) {
        if (!engine.isError() && index < memory.size()) {
            engine.recall(memory.get(index));
        }
    }

    /**
     * Clears the memory (MC).
     */
    public void memoryClear() {
        if (!engine.isError()) {
            memory.clear();
        }
    }

    /**
     * Recalls the result of a past calculation; does nothing if there is no calculation at that
     * position.
     *
     * @param index the position, 0 being the most recent
     * @throws IndexOutOfBoundsException if the index is negative
     */
    public void historyRecall(int index) {
        if (index < history.size()) {
            engine.recall(history.get(index).result());
        }
    }

    /**
     * Clears the history.
     */
    public void historyClear() {
        history.clear();
    }

    /**
     * Returns the text of the main display.
     *
     * @return the display text
     */
    public String displayText() {
        return engine.displayText();
    }

    /**
     * Returns the text of the expression line.
     *
     * @return the expression text
     */
    public String expressionText() {
        return engine.expressionText();
    }

    /**
     * Tells whether an error is shown.
     *
     * @return {@code true} if an error is shown
     */
    public boolean isError() {
        return engine.isError();
    }

    /**
     * Returns the memory values, the most recent first.
     *
     * @return an unmodifiable copy
     */
    public List<BigDecimal> memoryValues() {
        return memory.values();
    }

    /**
     * Returns the history, the most recent first.
     *
     * @return an unmodifiable copy
     */
    public List<Calculation> calculations() {
        return history.calculations();
    }

    /**
     * Captures the full state.
     *
     * @return the memento
     */
    public CalculatorMemento save() {
        return new CalculatorMemento(engine.saveState(), memory.values(), history.calculations());
    }

    /**
     * Reinstates a captured state.
     *
     * @param memento the memento
     */
    public void restore(CalculatorMemento memento) {
        Objects.requireNonNull(memento, "memento");
        engine.restoreState(memento.engine());
        memory.restore(memento.memory());
        history.restore(memento.history());
    }

    /**
     * Returns the engine, for tests in this package.
     *
     * @return the engine
     */
    CalculatorEngine engine() {
        return engine;
    }

    private void withShownValue(Consumer<BigDecimal> action) {
        if (engine.isError()) {
            return;
        }
        try {
            action.accept(engine.currentValue());
            engine.commitEntry();
        } catch (CalculationException e) {
            engine.signalError(e.kind());
        }
    }
}
