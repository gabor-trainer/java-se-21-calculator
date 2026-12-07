package hu.training.calculator.core;

/**
 * The kinds of calculation failure, each carrying the message shown on the display.
 */
public enum ErrorKind {

    /** A non-zero number was divided by zero. */
    DIVIDE_BY_ZERO("Cannot divide by zero"),

    /** Zero was divided by zero. */
    UNDEFINED_RESULT("Result is undefined"),

    /** The operation is not defined for its input, such as the square root of a negative number. */
    INVALID_INPUT("Invalid input"),

    /** The result is too large to be represented. */
    OVERFLOW("Overflow");

    private final String message;

    ErrorKind(String message) {
        this.message = message;
    }

    /**
     * Returns the message shown to the user.
     *
     * @return the display message
     */
    public String message() {
        return message;
    }
}
