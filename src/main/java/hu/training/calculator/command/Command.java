package hu.training.calculator.command;

import hu.training.calculator.core.Calculator;

/**
 * A user action on the calculator, such as a key press: the Command pattern, with the
 * {@link Calculator} as receiver. Commands are immutable values, so they can be bound to
 * buttons and keys once and executed any number of times.
 */
public sealed interface Command
        permits BasicCommand, DigitCommand, BinaryOperationCommand, UnaryOperationCommand,
        MemoryRecallCommand, HistoryRecallCommand {

    /**
     * Carries out the action.
     *
     * @param calculator the receiver
     */
    void execute(Calculator calculator);
}
