package hu.training.calculator.core;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

class CalculatorTest {

    private Calculator calculator;
    private CalculatorEngine engine;

    @BeforeEach
    void setUp() {
        calculator = new Calculator(new NumberFormatter('.', ','));
        engine = calculator.engine();
    }

    private void type(int... digits) {
        for (int digit : digits) {
            engine.inputDigit(digit);
        }
    }

    private void divideByZero() {
        type(5);
        engine.applyBinary(BinaryOperation.DIVIDE);
        type(0);
        calculator.evaluate();
    }

    @Test
    void evaluateRecordsCalculationsInHistory() {
        type(2);
        engine.applyBinary(BinaryOperation.ADD);
        type(3);

        calculator.evaluate();

        assertThat(calculator.calculations()).containsExactly(new Calculation("2 + 3 =", new BigDecimal("5")));
        assertThat(engine.displayText()).isEqualTo("5");
    }

    @Test
    void evaluateWithoutOperationRecordsNothing() {
        type(7);

        calculator.evaluate();

        assertThat(calculator.calculations()).isEmpty();
    }

    @Test
    void memoryStoreSavesTheShownValueAndEndsTheEntry() {
        type(4, 2);

        calculator.memoryStore();
        type(1);

        assertThat(calculator.memoryValues()).containsExactly(new BigDecimal("42"));
        assertThat(engine.displayText()).isEqualTo("1");
    }

    @Test
    void memoryAddAndSubtractUpdateTheMostRecentValue() {
        type(1, 0);
        calculator.memoryAdd();
        engine.clear();
        type(3);
        calculator.memorySubtract();

        assertThat(calculator.memoryValues()).containsExactly(new BigDecimal("7"));
    }

    @Test
    void memoryRecallShowsTheMostRecentValue() {
        type(8);
        calculator.memoryStore();
        engine.clear();

        calculator.memoryRecall();

        assertThat(engine.displayText()).isEqualTo("8");
    }

    @Test
    void memoryRecallOfEmptyMemoryDoesNothing() {
        type(8);

        calculator.memoryRecall();

        assertThat(engine.displayText()).isEqualTo("8");
    }

    @Test
    void memoryRecallByIndex() {
        type(1);
        calculator.memoryStore();
        type(2);
        calculator.memoryStore();

        calculator.memoryRecall(1);

        assertThat(engine.displayText()).isEqualTo("1");
    }

    @Test
    void memoryClearEmptiesTheMemory() {
        type(1);
        calculator.memoryStore();

        calculator.memoryClear();

        assertThat(calculator.memoryValues()).isEmpty();
    }

    @Test
    void memoryIsUnavailableWhileAnErrorIsShown() {
        type(9);
        calculator.memoryStore();
        divideByZero();

        calculator.memoryStore();
        calculator.memoryAdd();
        calculator.memorySubtract();
        calculator.memoryRecall();
        calculator.memoryClear();

        assertThat(calculator.memoryValues()).containsExactly(new BigDecimal("9"));
        assertThat(engine.isError()).isTrue();
    }

    @Test
    void historyRecallShowsAPastResult() {
        type(2);
        engine.applyBinary(BinaryOperation.MULTIPLY);
        type(3);
        calculator.evaluate();
        engine.clear();

        calculator.historyRecall(0);

        assertThat(engine.displayText()).isEqualTo("6");
    }

    @Test
    void historyRecallClearsAnError() {
        type(1);
        engine.applyBinary(BinaryOperation.ADD);
        type(1);
        calculator.evaluate();
        divideByZero();

        calculator.historyRecall(0);

        assertThat(engine.isError()).isFalse();
        assertThat(engine.displayText()).isEqualTo("2");
    }

    @Test
    void historyClearEmptiesTheHistory() {
        type(1);
        engine.applyBinary(BinaryOperation.ADD);
        calculator.evaluate();

        calculator.historyClear();

        assertThat(calculator.calculations()).isEmpty();
    }

    @Test
    void restoresASavedState() {
        type(3);
        calculator.memoryStore();
        engine.applyBinary(BinaryOperation.ADD);
        calculator.evaluate();
        CalculatorMemento saved = calculator.save();

        calculator.memoryClear();
        calculator.historyClear();
        engine.clear();
        calculator.restore(saved);

        assertThat(calculator.save()).isEqualTo(saved);
        assertThat(engine.displayText()).isEqualTo("6");
        assertThat(calculator.memoryValues()).containsExactly(new BigDecimal("3"));
        assertThat(calculator.calculations()).hasSize(1);
    }

    @Test
    void facadeDrivesTheEngine() {
        calculator.inputDigit(9);
        calculator.inputDecimalPoint();
        calculator.inputDigit(0);
        calculator.backspace();
        calculator.applyUnary(UnaryOperation.SQUARE_ROOT);
        calculator.applyBinary(BinaryOperation.MULTIPLY);
        calculator.inputDigit(5);
        calculator.clearEntry();
        calculator.inputDigit(4);

        assertThat(calculator.expressionText()).isEqualTo("3 ×");
        assertThat(calculator.displayText()).isEqualTo("4");

        calculator.percent();
        assertThat(calculator.displayText()).isEqualTo("0.04");

        calculator.clear();
        assertThat(calculator.displayText()).isEqualTo("0");
        assertThat(calculator.expressionText()).isEmpty();
        assertThat(calculator.isError()).isFalse();
    }

    @Test
    void exposesItsFormatter() {
        NumberFormatter formatter = new NumberFormatter(',', ' ');

        assertThat(new Calculator(formatter).formatter()).isSameAs(formatter);
    }

    @Test
    void rejectsNullFormatter() {
        assertThatNullPointerException().isThrownBy(() -> new Calculator(null));
    }

    @Test
    void memoryOverflowIsShownAsAnError() {
        engine.recall(new BigDecimal("9e9999"));
        calculator.memoryStore();

        calculator.memoryAdd();

        assertThat(calculator.isError()).isTrue();
        assertThat(calculator.displayText()).isEqualTo("Overflow");
        assertThat(calculator.memoryValues()).containsExactly(new BigDecimal("9e9999"));
    }

    @Test
    void recallingAMissingPositionDoesNothing() {
        type(4);

        calculator.memoryRecall(0);
        calculator.historyRecall(0);

        assertThat(calculator.displayText()).isEqualTo("4");
    }

    @Test
    void rejectsNullMemento() {
        assertThatNullPointerException().isThrownBy(() -> calculator.restore(null));
    }
}
