package hu.training.calculator.core;

import hu.training.calculator.core.EngineState.Phase;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

class RecordsTest {

    private static final EngineState STATE = new CalculatorEngine(new NumberFormatter('.', ',')).saveState();

    private static EngineState state(Phase phase, BigDecimal accumulator, BinaryOperation pending,
                                     BinaryOperation lastOperation, BigDecimal lastOperand, ErrorKind error) {
        return new EngineState(phase, "0", BigDecimal.ZERO, null, accumulator, pending,
                lastOperation, lastOperand, "", error);
    }

    @Test
    void engineStateAcceptsConsistentStates() {
        assertThat(state(Phase.ENTERING, null, null, null, null, null).phase()).isEqualTo(Phase.ENTERING);
        assertThat(state(Phase.ERROR, null, null, null, null, ErrorKind.OVERFLOW).error()).isEqualTo(ErrorKind.OVERFLOW);
        assertThat(state(Phase.AFTER_OPERATOR, BigDecimal.ONE, BinaryOperation.ADD, null, null, null).pending())
                .isEqualTo(BinaryOperation.ADD);
        assertThat(state(Phase.RESULT, BigDecimal.ONE, null, BinaryOperation.ADD, BigDecimal.ONE, null).lastOperand())
                .isEqualTo(BigDecimal.ONE);
    }

    @Test
    void engineStateShowsAnErrorExactlyInTheErrorPhase() {
        assertThatIllegalArgumentException().isThrownBy(() -> state(Phase.ERROR, null, null, null, null, null));
        assertThatIllegalArgumentException()
                .isThrownBy(() -> state(Phase.ENTERING, null, null, null, null, ErrorKind.OVERFLOW));
    }

    @Test
    void engineStateNeedsTheLeftOperandOfAPendingOperation() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> state(Phase.AFTER_OPERATOR, null, BinaryOperation.ADD, null, null, null));
    }

    @Test
    void engineStateNeedsTheOperandOfARepeatableOperation() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> state(Phase.RESULT, null, null, BinaryOperation.ADD, null, null));
        assertThatIllegalArgumentException()
                .isThrownBy(() -> state(Phase.RESULT, null, null, null, BigDecimal.ONE, null));
    }

    @Test
    void engineStateRequiresItsCoreComponents() {
        assertThatNullPointerException().isThrownBy(
                () -> new EngineState(null, "0", BigDecimal.ZERO, null, null, null, null, null, "", null));
        assertThatNullPointerException().isThrownBy(
                () -> new EngineState(Phase.ENTERING, null, BigDecimal.ZERO, null, null, null, null, null, "", null));
        assertThatNullPointerException().isThrownBy(
                () -> new EngineState(Phase.ENTERING, "0", null, null, null, null, null, null, "", null));
        assertThatNullPointerException().isThrownBy(
                () -> new EngineState(Phase.ENTERING, "0", BigDecimal.ZERO, null, null, null, null, null, null, null));
    }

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
