package hu.training.calculator.core;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class UnaryOperationTest {

    @ParameterizedTest(name = "{0}({1}) = {2}")
    @CsvSource({
            "RECIPROCAL, 4, 0.25",
            "RECIPROCAL, -0.5, -2",
            "SQUARE, -3, 9",
            "SQUARE, 1.5, 2.25",
            "SQUARE_ROOT, 81, 9",
            "SQUARE_ROOT, 0, 0",
            "NEGATE, 5, -5",
            "NEGATE, -2.5, 2.5"
    })
    void appliesTheOperation(UnaryOperation operation, String operand, String expected) {
        assertThat(operation.apply(new BigDecimal(operand))).isEqualByComparingTo(expected);
    }

    @Test
    void squareRootIsComputedToWorkingPrecision() {
        assertThat(UnaryOperation.SQUARE_ROOT.apply(new BigDecimal("2")))
                .isEqualTo(new BigDecimal("1.414213562373095048801688724209698"));
    }

    @Test
    void reciprocalOfZeroFails() {
        assertThatThrownBy(() -> UnaryOperation.RECIPROCAL.apply(BigDecimal.ZERO))
                .isInstanceOfSatisfying(CalculationException.class,
                        e -> assertThat(e.kind()).isEqualTo(ErrorKind.DIVIDE_BY_ZERO));
    }

    @Test
    void squareRootOfNegativeNumberIsInvalid() {
        assertThatThrownBy(() -> UnaryOperation.SQUARE_ROOT.apply(new BigDecimal("-1")))
                .isInstanceOfSatisfying(CalculationException.class,
                        e -> assertThat(e.kind()).isEqualTo(ErrorKind.INVALID_INPUT));
    }

    @Test
    void squaringHugeValuesOverflows() {
        assertThatThrownBy(() -> UnaryOperation.SQUARE.apply(new BigDecimal("1e5000")))
                .isInstanceOfSatisfying(CalculationException.class,
                        e -> assertThat(e.kind()).isEqualTo(ErrorKind.OVERFLOW));
    }

    @ParameterizedTest(name = "{0} describes {1} as {2}")
    @CsvSource(delimiter = '|', value = {
            "RECIPROCAL|4|1/(4)",
            "SQUARE|sqr(3)|sqr(sqr(3))",
            "SQUARE_ROOT|9|\u221A(9)",
            "NEGATE|5|negate(5)"
    })
    void describesItselfInTheExpressionLine(UnaryOperation operation, String operand, String expected) {
        assertThat(operation.describe(operand)).isEqualTo(expected);
    }
}
