package hu.training.calculator.command;

import hu.training.calculator.core.BinaryOperation;
import hu.training.calculator.core.Calculator;
import hu.training.calculator.core.UnaryOperation;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class ParameterizedCommandsTest {

    @Mock
    private Calculator calculator;

    @Test
    void digitTypesItsDigit() {
        new DigitCommand(7).execute(calculator);

        verify(calculator).inputDigit(7);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 9})
    void digitAcceptsTheDecimalDigits(int digit) {
        assertThat(new DigitCommand(digit).digit()).isEqualTo(digit);
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 10})
    void digitRejectsOtherValues(int digit) {
        assertThatIllegalArgumentException().isThrownBy(() -> new DigitCommand(digit));
    }

    @Test
    void binaryOperationPressesItsOperator() {
        new BinaryOperationCommand(BinaryOperation.DIVIDE).execute(calculator);

        verify(calculator).applyBinary(BinaryOperation.DIVIDE);
    }

    @Test
    void unaryOperationAppliesItsOperation() {
        new UnaryOperationCommand(UnaryOperation.SQUARE_ROOT).execute(calculator);

        verify(calculator).applyUnary(UnaryOperation.SQUARE_ROOT);
    }

    @Test
    void operationsAreRequired() {
        assertThatNullPointerException().isThrownBy(() -> new BinaryOperationCommand(null));
        assertThatNullPointerException().isThrownBy(() -> new UnaryOperationCommand(null));
    }

    @Test
    void memoryRecallRecallsItsIndex() {
        new MemoryRecallCommand(2).execute(calculator);

        verify(calculator).memoryRecall(2);
    }

    @Test
    void historyRecallRecallsItsIndex() {
        new HistoryRecallCommand(1).execute(calculator);

        verify(calculator).historyRecall(1);
    }

    @Test
    void indexesMustNotBeNegative() {
        assertThatIllegalArgumentException().isThrownBy(() -> new MemoryRecallCommand(-1));
        assertThatIllegalArgumentException().isThrownBy(() -> new HistoryRecallCommand(-1));
        assertThat(new MemoryRecallCommand(0).index()).isZero();
        assertThat(new HistoryRecallCommand(0).index()).isZero();
    }

    @Test
    void commandsAreValues() {
        assertThat(new DigitCommand(3)).isEqualTo(new DigitCommand(3));
        assertThat(new BinaryOperationCommand(BinaryOperation.ADD))
                .isEqualTo(new BinaryOperationCommand(BinaryOperation.ADD));
    }
}
