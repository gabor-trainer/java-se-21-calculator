package hu.training.calculator.core;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ArithmeticTest {

    @Test
    void normalizeRoundsToWorkingPrecision() {
        BigDecimal value = new BigDecimal("1.23456789012345678901234567890123456789");

        assertThat(Arithmetic.normalize(value)).isEqualTo(new BigDecimal("1.234567890123456789012345678901235"));
    }

    @Test
    void normalizeKeepsOrdinaryValues() {
        assertThat(Arithmetic.normalize(new BigDecimal("-42.5"))).isEqualTo(new BigDecimal("-42.5"));
    }

    @Test
    void normalizeTurnsAnyZeroIntoCanonicalZero() {
        assertThat(Arithmetic.normalize(new BigDecimal("0.000"))).isSameAs(BigDecimal.ZERO);
    }

    @Test
    void normalizeFlushesTinyValuesToZero() {
        assertThat(Arithmetic.normalize(new BigDecimal("1e-10001"))).isSameAs(BigDecimal.ZERO);
        assertThat(Arithmetic.normalize(new BigDecimal("-1e-10001"))).isSameAs(BigDecimal.ZERO);
    }

    @Test
    void normalizeKeepsTheSmallestRepresentableValue() {
        assertThat(Arithmetic.normalize(Arithmetic.UNDERFLOW_BOUND)).isEqualTo(Arithmetic.UNDERFLOW_BOUND);
    }

    @Test
    void normalizeAcceptsValuesJustBelowTheOverflowBound() {
        BigDecimal largest = new BigDecimal("9.99e9999");

        assertThat(Arithmetic.normalize(largest)).isEqualTo(largest);
    }

    @Test
    void normalizeRejectsValuesAtTheOverflowBound() {
        assertThatThrownBy(() -> Arithmetic.normalize(Arithmetic.OVERFLOW_BOUND))
                .isInstanceOf(CalculationException.class)
                .extracting(e -> ((CalculationException) e).kind())
                .isEqualTo(ErrorKind.OVERFLOW);
        assertThatThrownBy(() -> Arithmetic.normalize(Arithmetic.OVERFLOW_BOUND.negate()))
                .isInstanceOf(CalculationException.class);
    }

    @Test
    void percentDividesByOneHundred() {
        assertThat(Arithmetic.percent(new BigDecimal("50"))).isEqualByComparingTo("0.5");
    }
}
