package hu.training.calculator.command;

import hu.training.calculator.core.Calculator;

import java.util.function.Consumer;

/**
 * The commands that take no argument.
 */
public enum BasicCommand implements Command {

    /** Types the decimal separator. */
    DECIMAL_POINT(Calculator::inputDecimalPoint),

    /** Presses the percent key. */
    PERCENT(Calculator::percent),

    /** Presses equals. */
    EQUALS(Calculator::evaluate),

    /** Clears everything (C). */
    CLEAR(Calculator::clear),

    /** Clears the current entry (CE). */
    CLEAR_ENTRY(Calculator::clearEntry),

    /** Deletes the last typed character. */
    BACKSPACE(Calculator::backspace),

    /** Stores the shown value in memory (MS). */
    MEMORY_STORE(Calculator::memoryStore),

    /** Recalls the most recent memory value (MR). */
    MEMORY_RECALL(Calculator::memoryRecall),

    /** Adds the shown value to memory (M+). */
    MEMORY_ADD(Calculator::memoryAdd),

    /** Subtracts the shown value from memory (M−). */
    MEMORY_SUBTRACT(Calculator::memorySubtract),

    /** Clears the memory (MC). */
    MEMORY_CLEAR(Calculator::memoryClear),

    /** Clears the history. */
    HISTORY_CLEAR(Calculator::historyClear);

    private final Consumer<Calculator> action;

    BasicCommand(Consumer<Calculator> action) {
        this.action = action;
    }

    @Override
    public void execute(Calculator calculator) {
        action.accept(calculator);
    }
}
