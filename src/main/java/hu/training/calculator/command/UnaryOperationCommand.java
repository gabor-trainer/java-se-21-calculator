package hu.training.calculator.command;

import hu.training.calculator.core.Calculator;
import hu.training.calculator.core.UnaryOperation;

import java.util.Objects;

/**
 * Presses a unary operation key.
 *
 * @param operation the operation
 */
public record UnaryOperationCommand(UnaryOperation operation) implements Command {

    /**
     * Validates the operation.
     *
     * @param operation the operation
     */
    public UnaryOperationCommand {
        Objects.requireNonNull(operation, "operation");
    }

    @Override
    public void execute(Calculator calculator) {
        calculator.engine().applyUnary(operation);
    }
}
