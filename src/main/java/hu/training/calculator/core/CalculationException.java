package hu.training.calculator.core;

import java.util.Objects;

/**
 * Signals that an arithmetic operation has no representable result.
 */
public final class CalculationException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final ErrorKind kind;

    /**
     * Creates an exception of the given kind.
     *
     * @param kind the kind of failure
     */
    public CalculationException(ErrorKind kind) {
        super(Objects.requireNonNull(kind, "kind").message());
        this.kind = kind;
    }

    /**
     * Returns the kind of failure.
     *
     * @return the error kind
     */
    public ErrorKind kind() {
        return kind;
    }
}
