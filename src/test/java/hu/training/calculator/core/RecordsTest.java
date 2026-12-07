package hu.training.calculator.core;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

class RecordsTest {

    private static final EngineState STATE = new CalculatorEngine(new NumberFormatter('.', ',')).saveState();

    @Test
    void calculationRequiresBothComponents() {
        assertThatNullPointerException().isThrownBy(() -> new Calculation(null, BigDecimal.ONE));
        assertThatNullPointerException().isThrownBy(() -> new Calculation("1 =", null));
    }

    @Test
    void mementoCopiesItsLists() {
        List<BigDecimal> memory = new ArrayList<>(List.of(BigDecimal.ONE));
        List<Calculation> history = new ArrayList<>(List.of(new Calculation("1 =", BigDecimal.ONE)));

        CalculatorMemento memento = new CalculatorMemento(STATE, memory, history);
        memory.clear();
        history.clear();

        assertThat(memento.engine()).isEqualTo(STATE);
        assertThat(memento.memory()).containsExactly(BigDecimal.ONE);
        assertThat(memento.history()).hasSize(1);
    }

    @Test
    void mementoRequiresAllComponents() {
        List<BigDecimal> memory = List.of();
        List<Calculation> history = List.of();

        assertThatNullPointerException().isThrownBy(() -> new CalculatorMemento(null, memory, history));
        assertThatNullPointerException().isThrownBy(() -> new CalculatorMemento(STATE, null, history));
        assertThatNullPointerException().isThrownBy(() -> new CalculatorMemento(STATE, memory, null));
    }
}
