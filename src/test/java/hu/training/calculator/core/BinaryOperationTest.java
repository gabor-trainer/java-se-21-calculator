package hu.training.calculator.core;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class BinaryOperationTest {

    @ParameterizedTest(name = "{1} {0} {2} = {3}")
    @CsvSource({
            "ADD, 2, 3, 5",
            "ADD, 0.1, 0.2, 0.3",
            "SUBTRACT, 2, 3, -1",
            "MULTIPLY, 2.5, 4, 10",
            "MULTIPLY, -3, 3, -9",
            "DIVIDE, 7, 2, 3.5",
            "DIVIDE, 0, 5, 0"
    })
    void appliesTheOperation(BinaryOperation operation, String left, String right, String expected) {
        assertThat(operation.apply(new BigDecimal(left), new BigDecimal(right))).isEqualByComparingTo(expected);
    }

    @Test
    void divisionIsRoundedToWorkingPrecision() {
        BigDecimal third = BinaryOperation.DIVIDE.apply(BigDecimal.ONE, new BigDecimal("3"));

        assertThat(third.precision()).isEqualTo(Arithmetic.CONTEXT.getPrecision());
    }

    @Test
    void dividingByZeroFails() {
        assertThatThrownBy(() -> BinaryOperation.DIVIDE.apply(BigDecimal.ONE, BigDecimal.ZERO))
                .isInstanceOfSatisfying(CalculationException.class,
                        e -> assertThat(e.kind()).isEqualTo(ErrorKind.DIVIDE_BY_ZERO));
    }

    @Test
    void dividingZeroByZeroIsUndefined() {
        assertThatThrownBy(() -> BinaryOperation.DIVIDE.apply(BigDecimal.ZERO, BigDecimal.ZERO))
                .isInstanceOfSatisfying(CalculationException.class,
                        e -> assertThat(e.kind()).isEqualTo(ErrorKind.UNDEFINED_RESULT));
    }

    @Test
    void resultsOutOfRangeOverflow() {
        BigDecimal huge = new BigDecimal("1e6000");

        assertThatThrownBy(() -> BinaryOperation.MULTIPLY.apply(huge, huge))
                .isInstanceOfSatisfying(CalculationException.class,
                        e -> assertThat(e.kind()).isEqualTo(ErrorKind.OVERFLOW));
    }

    @Test
    void symbolsMatchTheKeypad() {
        assertThat(BinaryOperation.ADD.symbol()).isEqualTo("+");
        assertThat(BinaryOperation.SUBTRACT.symbol()).isEqualTo("\u2212");
        assertThat(BinaryOperation.MULTIPLY.symbol()).isEqualTo("\u00D7");
        assertThat(BinaryOperation.DIVIDE.symbol()).isEqualTo("\u00F7");
    }

    @ParameterizedTest(name = "{1} {0} {2}% -> {3}")
    @CsvSource({
            "ADD, 200, 10, 20",
            "SUBTRACT, 50, 50, 25",
            "MULTIPLY, 200, 10, 0.1",
            "DIVIDE, 200, 50, 0.5"
    })
    void percentDependsOnTheOperation(BinaryOperation operation, String left, String right, String expected) {
        assertThat(operation.percent(new BigDecimal(left), new BigDecimal(right))).isEqualByComparingTo(expected);
    }
}
