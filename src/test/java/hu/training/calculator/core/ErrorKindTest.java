package hu.training.calculator.core;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

class ErrorKindTest {

    @Test
    void eachKindHasItsDisplayMessage() {
        assertThat(ErrorKind.DIVIDE_BY_ZERO.message()).isEqualTo("Cannot divide by zero");
        assertThat(ErrorKind.UNDEFINED_RESULT.message()).isEqualTo("Result is undefined");
        assertThat(ErrorKind.INVALID_INPUT.message()).isEqualTo("Invalid input");
        assertThat(ErrorKind.OVERFLOW.message()).isEqualTo("Overflow");
    }

    @Test
    void exceptionCarriesKindAndMessage() {
        CalculationException exception = new CalculationException(ErrorKind.OVERFLOW);

        assertThat(exception.kind()).isEqualTo(ErrorKind.OVERFLOW);
        assertThat(exception).hasMessage("Overflow");
    }

    @Test
    void exceptionRequiresKind() {
        assertThatNullPointerException().isThrownBy(() -> new CalculationException(null));
    }
}
