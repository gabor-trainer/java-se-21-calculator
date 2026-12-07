package hu.training.calculator.ui;

import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

@OnEdt
class ActionsTest {

    @Test
    void actionRunsTheTask() {
        AtomicInteger runs = new AtomicInteger();

        Actions.of(runs::incrementAndGet).actionPerformed(null);

        assertThat(runs).hasValue(1);
    }

    @Test
    void requiresATask() {
        assertThatNullPointerException().isThrownBy(() -> Actions.of(null));
    }
}
