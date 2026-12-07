package hu.training.calculator.core;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * The completed calculations, the most recent first.
 */
public final class History {

    private final List<Calculation> calculations = new ArrayList<>();

    /**
     * Records a calculation.
     *
     * @param calculation the calculation
     */
    public void add(Calculation calculation) {
        calculations.addFirst(Objects.requireNonNull(calculation, "calculation"));
    }

    /**
     * Removes every calculation.
     */
    public void clear() {
        calculations.clear();
    }

    /**
     * Returns a recorded calculation.
     *
     * @param index the position, 0 being the most recent
     * @return the calculation
     * @throws IndexOutOfBoundsException if there is no such calculation
     */
    public Calculation get(int index) {
        return calculations.get(index);
    }

    /**
     * Returns the recorded calculations, the most recent first.
     *
     * @return an unmodifiable copy
     */
    public List<Calculation> calculations() {
        return List.copyOf(calculations);
    }

    /**
     * Replaces the recorded calculations, as captured by {@link #calculations()}.
     *
     * @param restored the calculations, the most recent first
     */
    public void restore(List<Calculation> restored) {
        List<Calculation> copy = List.copyOf(restored);
        calculations.clear();
        calculations.addAll(copy);
    }
}
