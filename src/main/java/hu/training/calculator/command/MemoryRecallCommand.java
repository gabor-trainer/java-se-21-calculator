package hu.training.calculator.command;

import hu.training.calculator.core.Calculator;

/**
 * Recalls a value from the memory list.
 *
 * @param index the position, 0 being the most recent
 */
public record MemoryRecallCommand(int index) implements Command {

    /**
     * Validates the index.
     *
     * @param index the position
     * @throws IllegalArgumentException if the index is negative
     */
    public MemoryRecallCommand {
        if (index < 0) {
            throw new IllegalArgumentException("Negative index: " + index);
        }
    }

    @Override
    public void execute(Calculator calculator) {
        calculator.memoryRecall(index);
    }
}
