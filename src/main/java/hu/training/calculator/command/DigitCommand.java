package hu.training.calculator.command;

import hu.training.calculator.core.Calculator;

/**
 * Types a digit.
 *
 * @param digit the digit, from 0 to 9
 */
public record DigitCommand(int digit) implements Command {

    /**
     * Validates the digit.
     *
     * @param digit the digit
     * @throws IllegalArgumentException if the digit is out of range
     */
    public DigitCommand {
        if (digit < 0 || digit > 9) {
            throw new IllegalArgumentException("Not a decimal digit: " + digit);
        }
    }

    @Override
    public void execute(Calculator calculator) {
        calculator.engine().inputDigit(digit);
    }
}
