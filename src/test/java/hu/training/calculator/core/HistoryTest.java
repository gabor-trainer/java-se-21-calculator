package hu.training.calculator.core;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

class HistoryTest {

    private static final Calculation FIRST = new Calculation("1 + 1 =", new BigDecimal("2"));
    private static final Calculation SECOND = new Calculation("2 \u00D7 3 =", new BigDecimal("6"));

    private final History history = new History();

    @Test
    void startsEmpty() {
        assertThat(history.calculations()).isEmpty();
    }

    @Test
    void keepsTheMostRecentFirst() {
        history.add(FIRST);
        history.add(SECOND);

        assertThat(history.calculations()).containsExactly(SECOND, FIRST);
        assertThat(history.get(0)).isEqualTo(SECOND);
    }

    @Test
    void keepsOnlyTheMostRecentCalculations() {
        for (int i = 0; i <= History.CAPACITY; i++) {
            history.add(new Calculation(i + " =", BigDecimal.valueOf(i)));
        }

        assertThat(history.size()).isEqualTo(History.CAPACITY);
        assertThat(history.get(0).expression()).isEqualTo(History.CAPACITY + " =");
        assertThat(history.get(History.CAPACITY - 1).expression()).isEqualTo("1 =");
    }

    @Test
    void clearRemovesEverything() {
        history.add(FIRST);

        history.clear();

        assertThat(history.calculations()).isEmpty();
    }

    @Test
    void calculationsIsAnUnmodifiableSnapshot() {
        history.add(FIRST);
        List<Calculation> snapshot = history.calculations();

        history.add(SECOND);

        assertThat(snapshot).containsExactly(FIRST);
        assertThatExceptionOfType(UnsupportedOperationException.class).isThrownBy(snapshot::clear);
    }

    @Test
    void restoreReplacesTheCalculations() {
        history.add(FIRST);

        history.restore(List.of(SECOND));

        assertThat(history.calculations()).containsExactly(SECOND);
    }

    @Test
    void getOutsideTheListFails() {
        assertThatExceptionOfType(IndexOutOfBoundsException.class).isThrownBy(() -> history.get(0));
    }

    @Test
    void rejectsNulls() {
        assertThatNullPointerException().isThrownBy(() -> history.add(null));
        assertThatNullPointerException().isThrownBy(() -> history.restore(null));
    }
}
