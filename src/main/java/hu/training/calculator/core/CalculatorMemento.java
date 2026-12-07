package hu.training.calculator.core;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

/**
 * An immutable snapshot of a whole {@link Calculator}, used for undo and redo.
 *
 * @param engine  the engine state
 * @param memory  the memory values, the most recent first
 * @param history the history, the most recent first
 */
public record CalculatorMemento(EngineState engine, List<BigDecimal> memory, List<Calculation> history) {

    /**
     * Validates the components and makes the lists immutable.
     *
     * @param engine  the engine state
     * @param memory  the memory values
     * @param history the history
     */
    public CalculatorMemento {
        Objects.requireNonNull(engine, "engine");
        memory = List.copyOf(memory);
        history = List.copyOf(history);
    }
}
