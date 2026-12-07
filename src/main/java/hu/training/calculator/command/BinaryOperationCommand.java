package hu.training.calculator.command;

import hu.training.calculator.core.BinaryOperation;
import hu.training.calculator.core.Calculator;

import java.util.Objects;

/**
 * Presses a binary operator key.
 *
 * @param operation the operation
 */
public record BinaryOperationCommand(BinaryOperation operation) implements Command {

    /**
     * Validates the operation.
     *
     * @param operation the operation
     */
    public BinaryOperationCommand {
        Objects.requireNonNull(operation, "operation");
    }

    @Override
    public void execute(Calculator calculator) {
        calculator.engine().applyBinary(operation);
    }
}
