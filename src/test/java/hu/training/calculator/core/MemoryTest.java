package hu.training.calculator.core;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

class MemoryTest {

    private final Memory memory = new Memory();

    private static BigDecimal number(String value) {
        return new BigDecimal(value);
    }

    @Test
    void startsEmpty() {
        assertThat(memory.isEmpty()).isTrue();
        assertThat(memory.values()).isEmpty();
    }

    @Test
    void storeAddsANewValueOnTop() {
        memory.store(number("1"));
        memory.store(number("2"));

        assertThat(memory.isEmpty()).isFalse();
        assertThat(memory.values()).containsExactly(number("2"), number("1"));
        assertThat(memory.get(0)).isEqualTo(number("2"));
        assertThat(memory.get(1)).isEqualTo(number("1"));
    }

    @Test
    void addToEmptyMemoryStoresTheValue() {
        memory.add(number("5"));

        assertThat(memory.values()).containsExactly(number("5"));
    }

    @Test
    void addUpdatesTheMostRecentValue() {
        memory.store(number("1"));
        memory.store(number("10"));

        memory.add(number("5"));

        assertThat(memory.values()).containsExactly(number("15"), number("1"));
    }

    @Test
    void subtractFromEmptyMemoryStoresTheNegation() {
        memory.subtract(number("5"));

        assertThat(memory.values()).containsExactly(number("-5"));
    }

    @Test
    void subtractUpdatesTheMostRecentValue() {
        memory.store(number("10"));

        memory.subtract(number("4"));

        assertThat(memory.values()).containsExactly(number("6"));
    }

    @Test
    void clearRemovesEverything() {
        memory.store(number("1"));

        memory.clear();

        assertThat(memory.isEmpty()).isTrue();
    }

    @Test
    void valuesIsAnUnmodifiableSnapshot() {
        memory.store(number("1"));
        List<BigDecimal> snapshot = memory.values();

        memory.store(number("2"));

        assertThat(snapshot).containsExactly(number("1"));
        assertThatExceptionOfType(UnsupportedOperationException.class).isThrownBy(snapshot::clear);
    }

    @Test
    void restoreReplacesTheValues() {
        memory.store(number("9"));

        memory.restore(List.of(number("1"), number("2")));

        assertThat(memory.values()).containsExactly(number("1"), number("2"));
    }

    @Test
    void getOutsideTheStackFails() {
        assertThatExceptionOfType(IndexOutOfBoundsException.class).isThrownBy(() -> memory.get(0));
    }

    @Test
    void rejectsNullValues() {
        assertThatNullPointerException().isThrownBy(() -> memory.store(null));
        assertThatNullPointerException().isThrownBy(() -> memory.add(null));
        assertThatNullPointerException().isThrownBy(() -> memory.subtract(null));
        assertThatNullPointerException().isThrownBy(() -> memory.restore(null));
    }
}
