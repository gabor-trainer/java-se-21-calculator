package hu.training.calculator.core;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * The calculator memory: a stack of stored values, the most recent first, as in the Windows
 * calculator. M+ and M− act on the most recent value.
 */
public final class Memory {

    private final List<BigDecimal> values = new ArrayList<>();

    /**
     * Stores a value on top of the stack (MS).
     *
     * @param value the value
     */
    public void store(BigDecimal value) {
        values.addFirst(Objects.requireNonNull(value, "value").stripTrailingZeros());
    }

    /**
     * Adds to the most recent value, or stores the value if memory is empty (M+).
     *
     * @param value the value to add
     * @throws CalculationException with {@link ErrorKind#OVERFLOW} if the sum is too large; the
     *                              memory is then left unchanged
     */
    public void add(BigDecimal value) {
        combine(value);
    }

    /**
     * Subtracts from the most recent value, or stores its negation if memory is empty (M−).
     *
     * @param value the value to subtract
     * @throws CalculationException with {@link ErrorKind#OVERFLOW} if the difference is too large;
     *                              the memory is then left unchanged
     */
    public void subtract(BigDecimal value) {
        combine(value.negate());
    }

    /**
     * Removes every value (MC).
     */
    public void clear() {
        values.clear();
    }

    /**
     * Tells whether memory holds no value.
     *
     * @return {@code true} if empty
     */
    public boolean isEmpty() {
        return values.isEmpty();
    }

    /**
     * Returns the number of stored values.
     *
     * @return the number of values
     */
    public int size() {
        return values.size();
    }

    /**
     * Returns a stored value.
     *
     * @param index the position, 0 being the most recent
     * @return the value
     * @throws IndexOutOfBoundsException if there is no such value
     */
    public BigDecimal get(int index) {
        return values.get(index);
    }

    /**
     * Returns the stored values, the most recent first.
     *
     * @return an unmodifiable copy
     */
    public List<BigDecimal> values() {
        return List.copyOf(values);
    }

    /**
     * Replaces the stored values, as captured by {@link #values()}.
     *
     * @param restored the values, the most recent first
     */
    public void restore(List<BigDecimal> restored) {
        List<BigDecimal> copy = List.copyOf(restored);
        values.clear();
        values.addAll(copy);
    }

    private void combine(BigDecimal value) {
        Objects.requireNonNull(value, "value");
        if (values.isEmpty()) {
            values.add(value.stripTrailingZeros());
        } else {
            values.set(0, Arithmetic.add(values.getFirst(), value));
        }
    }
}
