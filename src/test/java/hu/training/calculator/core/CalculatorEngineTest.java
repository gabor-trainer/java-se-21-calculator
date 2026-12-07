package hu.training.calculator.core;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

class CalculatorEngineTest {

    private CalculatorEngine engine;

    @BeforeEach
    void setUp() {
        engine = new CalculatorEngine(new NumberFormatter('.', ','));
    }

    /**
     * Presses keys: digits, {@code .}, {@code + - * /}, {@code =}, {@code %}, {@code r} (1/x),
     * {@code q} (x²), {@code s} (√x), {@code n} (+/−), {@code b} (backspace), {@code e} (CE),
     * {@code c} (C).
     */
    private void press(String keys) {
        for (char key : keys.toCharArray()) {
            if (Character.isDigit(key)) {
                engine.inputDigit(key - '0');
                continue;
            }
            switch (key) {
                case '.' -> engine.inputDecimalPoint();
                case '+' -> engine.applyBinary(BinaryOperation.ADD);
                case '-' -> engine.applyBinary(BinaryOperation.SUBTRACT);
                case '*' -> engine.applyBinary(BinaryOperation.MULTIPLY);
                case '/' -> engine.applyBinary(BinaryOperation.DIVIDE);
                case '=' -> engine.evaluate();
                case '%' -> engine.percent();
                case 'r' -> engine.applyUnary(UnaryOperation.RECIPROCAL);
                case 'q' -> engine.applyUnary(UnaryOperation.SQUARE);
                case 's' -> engine.applyUnary(UnaryOperation.SQUARE_ROOT);
                case 'n' -> engine.applyUnary(UnaryOperation.NEGATE);
                case 'b' -> engine.backspace();
                case 'e' -> engine.clearEntry();
                case 'c' -> engine.clear();
                default -> throw new IllegalArgumentException("Unknown key: " + key);
            }
        }
    }

    private void assertScreen(String expression, String display) {
        assertThat(engine.expressionText()).as("expression").isEqualTo(expression);
        assertThat(engine.displayText()).as("display").isEqualTo(display);
    }

    @Test
    void startsAtZero() {
        assertScreen("", "0");
        assertThat(engine.isError()).isFalse();
        assertThat(engine.currentValue()).isEqualByComparingTo("0");
    }

    @Test
    void rejectsNullFormatter() {
        assertThatNullPointerException().isThrownBy(() -> new CalculatorEngine(null));
    }

    @Nested
    @DisplayName("number entry")
    class Entry {

        @Test
        void typedDigitsReplaceTheInitialZero() {
            press("0042");

            assertScreen("", "42");
            assertThat(engine.currentValue()).isEqualByComparingTo("42");
        }

        @Test
        void groupsDigitsWhileTyping() {
            press("1234567");

            assertScreen("", "1,234,567");
        }

        @Test
        void keepsTrailingDecimalPointAndZeros() {
            press("5.");
            assertScreen("", "5.");

            press("00");
            assertScreen("", "5.00");
        }

        @Test
        void ignoresSecondDecimalPoint() {
            press("1.5.2");

            assertScreen("", "1.52");
        }

        @Test
        void decimalPointStartsFromZero() {
            press(".5");

            assertScreen("", "0.5");
        }

        @Test
        void acceptsAtMostSixteenDigits() {
            press("12345678901234567");

            assertScreen("", "1,234,567,890,123,456");
        }

        @Test
        void leadingZeroOfAFractionDoesNotCountAsDigit() {
            press("0.12345678901234567");

            assertScreen("", "0.1234567890123456");
        }

        @Test
        void signDoesNotCountAsDigit() {
            press("123456789012345n6");

            assertScreen("", "-1,234,567,890,123,456");
        }

        @ParameterizedTest
        @ValueSource(ints = {-1, 10})
        void rejectsNonDigits(int digit) {
            assertThatIllegalArgumentException().isThrownBy(() -> engine.inputDigit(digit));
        }
    }

    @Nested
    @DisplayName("backspace")
    class Backspace {

        @Test
        void deletesTheLastCharacter() {
            press("123b");

            assertScreen("", "12");
            assertThat(engine.currentValue()).isEqualByComparingTo("12");
        }

        @Test
        void deletingTheLastDigitLeavesZero() {
            press("5b");

            assertScreen("", "0");
        }

        @Test
        void zeroStaysZero() {
            press("b");

            assertScreen("", "0");
        }

        @Test
        void deletingTheLastDigitOfANegativeNumberLeavesZero() {
            press("5nb");

            assertScreen("", "0");
        }

        @Test
        void negativeZeroBecomesZero() {
            press("0.5nb");
            assertScreen("", "-0.");

            press("b");
            assertScreen("", "0");
        }

        @Test
        void clearsTheExpressionAfterEquals() {
            press("2+3=b");

            assertScreen("", "5");
        }

        @Test
        void doesNotEditComputedValues() {
            press("5+b");
            assertScreen("5 +", "5");

            press("9sb");
            assertScreen("5 + √(9)", "3");
        }
    }

    @Nested
    @DisplayName("binary operations")
    class Binary {

        @Test
        void operatorShowsTheLeftOperand() {
            press("1234+");

            assertScreen("1,234 +", "1,234");
        }

        @Test
        void addsTwoNumbers() {
            press("12+3=");

            assertScreen("12 + 3 =", "15");
        }

        @ParameterizedTest(name = "{0} -> {1}")
        @CsvSource(delimiter = '|', value = {
                "9-12=|9 − 12 =|-3",
                "2.5*4=|2.5 × 4 =|10",
                "1/4=|1 ÷ 4 =|0.25",
                "2/3=|2 ÷ 3 =|0.6666666666666667",
                "1/3*3=|0.3333333333333333 × 3 =|1",
                "0.1+0.2=|0.1 + 0.2 =|0.3",
                "1/3*3-1=|1 − 1 =|0",
                "10/3*3-10=|10 − 10 =|0"
        })
        void computes(String keys, String expression, String display) {
            press(keys);

            assertScreen(expression, display);
        }

        @Test
        void chainsWithoutPrecedence() {
            press("2+3*");
            assertScreen("5 ×", "5");

            press("4=");
            assertScreen("5 × 4 =", "20");
        }

        @Test
        void anotherOperatorReplacesThePendingOne() {
            press("5+*");
            assertScreen("5 ×", "5");

            press("=");
            assertScreen("5 × 5 =", "25");
        }

        @Test
        void equalsWithoutRightOperandReusesTheLeft() {
            press("5+=");

            assertScreen("5 + 5 =", "10");
        }

        @Test
        void repeatedEqualsRepeatsTheLastOperation() {
            press("2+3==");

            assertScreen("5 + 3 =", "8");
        }

        @Test
        void equalsAppliesTheLastOperationToANewNumber() {
            press("2+3=4=");

            assertScreen("4 + 3 =", "7");
        }

        @Test
        void equalsAloneShowsTheValue() {
            press("5");

            assertThat(engine.evaluate()).isEmpty();
            assertScreen("5 =", "5");
        }

        @Test
        void evaluateReturnsTheCalculation() {
            press("6*7");

            Optional<Calculation> calculation = engine.evaluate();

            assertThat(calculation).hasValueSatisfying(c -> {
                assertThat(c.expression()).isEqualTo("6 × 7 =");
                assertThat(c.result()).isEqualByComparingTo("42");
            });
        }

        @Test
        void digitAfterResultStartsANewCalculation() {
            press("2+3=7");

            assertScreen("", "7");
        }

        @Test
        void operatorAfterResultContinuesWithIt() {
            press("2+3=+");

            assertScreen("5 +", "5");
        }

        @Test
        void decimalPointAfterOperatorStartsTheRightOperand() {
            press("5+.");

            assertScreen("5 +", "0.");
        }

        @Test
        void rejectsNullOperation() {
            assertThatNullPointerException().isThrownBy(() -> engine.applyBinary(null));
        }
    }

    @Nested
    @DisplayName("unary operations")
    class Unary {

        @ParameterizedTest(name = "{0} -> {1}")
        @CsvSource(delimiter = '|', value = {
                "9s|√(9)|3",
                "4r|1/(4)|0.25",
                "3qq|sqr(sqr(3))|81",
                "5+9s|5 + √(9)|3",
                "5+q|5 + sqr(5)|25",
                "2+3=q|sqr(5)|25",
                "2+3=n|negate(5)|-5",
                "5+n|5 + negate(5)|-5"
        })
        void writeThemselvesIntoTheExpression(String keys, String expression, String display) {
            press(keys);

            assertScreen(expression, display);
        }

        @Test
        void resultBecomesTheRightOperand() {
            press("5+9s=");

            assertScreen("5 + √(9) =", "8");
        }

        @Test
        void resultRepeatsTheLastOperation() {
            press("2+3=q=");

            assertScreen("sqr(5) + 3 =", "28");
        }

        @Test
        void equalsShowsTheUnaryExpression() {
            press("9s=");

            assertScreen("√(9) =", "3");
        }

        @Test
        void digitReplacesTheComputedOperand() {
            press("5+9s7");

            assertScreen("5 +", "7");
        }

        @Test
        void negateTogglesTheSignWhileTyping() {
            press("5n");
            assertScreen("", "-5");
            assertThat(engine.currentValue()).isEqualByComparingTo("-5");

            press("n");
            assertScreen("", "5");
        }

        @Test
        void negateKeepsTheTypedForm() {
            press("5.n");

            assertScreen("", "-5.");
        }

        @Test
        void negateRemovesASignLeftOnZero() {
            press("0.5nb");
            assertScreen("", "-0.");

            press("n");
            assertScreen("", "0.");

            press("n");
            assertScreen("", "0.");
        }

        @Test
        void negateLeavesZeroUnsigned() {
            press("0.n");

            assertScreen("", "0.");
        }

        @Test
        void rejectsNullOperation() {
            assertThatNullPointerException().isThrownBy(() -> engine.applyUnary(null));
        }
    }

    @Nested
    @DisplayName("percent")
    class Percent {

        @Test
        void additionTakesAPercentageOfTheLeftOperand() {
            press("200+10%");
            assertScreen("200 + 20", "20");

            press("=");
            assertScreen("200 + 20 =", "220");
        }

        @Test
        void multiplicationDividesByOneHundred() {
            press("200*10%");
            assertScreen("200 × 0.1", "0.1");

            press("=");
            assertScreen("200 × 0.1 =", "20");
        }

        @Test
        void withoutPendingOperationGivesZero() {
            press("50%");

            assertScreen("0", "0");
        }

        @Test
        void overflowShowsAnError() {
            engine.recall(new BigDecimal("1e9999"));
            press("+");
            engine.recall(new BigDecimal("1e9999"));
            press("%");

            assertThat(engine.isError()).isTrue();
            assertScreen("1.e+9999 + 1.e+9999%", "Overflow");
        }
    }

    @Nested
    @DisplayName("errors")
    class Errors {

        @ParameterizedTest(name = "{0} -> {2}")
        @CsvSource(delimiter = '|', value = {
                "5/0=|5 ÷ 0 =|Cannot divide by zero",
                "0/0=|0 ÷ 0 =|Result is undefined",
                "5/0+|5 ÷ 0 +|Cannot divide by zero",
                "0r|1/(0)|Cannot divide by zero",
                "9ns|√(-9)|Invalid input",
                "2+0r|2 + 1/(0)|Cannot divide by zero"
        })
        void areShownWithTheFailedExpression(String keys, String expression, String display) {
            press(keys);

            assertThat(engine.isError()).isTrue();
            assertScreen(expression, display);
            assertThat(engine.currentValue()).isEqualByComparingTo("0");
        }

        @Test
        void overflowOnRepeatedEquals() {
            engine.recall(new BigDecimal("1e5000"));
            press("*");
            engine.recall(new BigDecimal("1e4000"));
            press("=");
            assertScreen("1.e+5000 × 1.e+4000 =", "1.e+9000");

            press("=");

            assertScreen("1.e+9000 × 1.e+4000 =", "Overflow");
        }

        @Test
        void operationsAreIgnored() {
            press("5/0=+qn%");

            assertScreen("5 ÷ 0 =", "Cannot divide by zero");
        }

        @ParameterizedTest(name = "{0} -> {1}")
        @CsvSource(delimiter = '|', value = {
                "7|7",
                ".|0.",
                "=|0",
                "b|0",
                "e|0",
                "c|0"
        })
        void areClearedByInput(String keys, String display) {
            press("5/0=");

            press(keys);

            assertThat(engine.isError()).isFalse();
            assertScreen("", display);
        }

        @Test
        void areClearedByRecall() {
            press("5/0=");

            engine.recall(new BigDecimal("7"));

            assertThat(engine.isError()).isFalse();
            assertScreen("", "7");
        }

        @Test
        void clearTheRepeatableOperation() {
            press("5/0=3=");

            assertScreen("3 =", "3");
        }
    }

    @Nested
    @DisplayName("signalled errors")
    class SignalledErrors {

        @Test
        void showTheErrorAndKeepTheExpression() {
            press("5+3");

            engine.signalError(ErrorKind.OVERFLOW);

            assertThat(engine.isError()).isTrue();
            assertScreen("5 +", "Overflow");
        }

        @Test
        void rejectNullKind() {
            assertThatNullPointerException().isThrownBy(() -> engine.signalError(null));
        }
    }

    @Nested
    @DisplayName("clearing")
    class Clearing {

        @Test
        void clearEntryKeepsThePendingOperation() {
            press("5+3e");
            assertScreen("5 +", "0");

            press("2=");
            assertScreen("5 + 2 =", "7");
        }

        @Test
        void clearEntryDiscardsAComputedOperand() {
            press("5+9se");

            assertScreen("5 +", "0");
        }

        @Test
        void clearEntryAfterResultClearsEverything() {
            press("2+3=e=");

            assertScreen("0 =", "0");
        }

        @Test
        void clearResetsEverything() {
            press("2+3=5+3c");
            assertScreen("", "0");

            press("=");
            assertScreen("0 =", "0");
        }
    }

    @Nested
    @DisplayName("recall and commit")
    class RecallAndCommit {

        @Test
        void recalledValueBecomesTheRightOperand() {
            press("5+");

            engine.recall(new BigDecimal("3"));
            assertScreen("5 +", "3");

            press("=");
            assertScreen("5 + 3 =", "8");
        }

        @Test
        void digitReplacesTheRecalledValue() {
            engine.recall(new BigDecimal("3"));

            press("4");

            assertScreen("", "4");
        }

        @Test
        void rejectsNullValue() {
            assertThatNullPointerException().isThrownBy(() -> engine.recall(null));
        }

        @Test
        void commitEndsTheTypedNumber() {
            press("5.");

            engine.commitEntry();
            assertScreen("", "5");

            press("3");
            assertScreen("", "3");
        }

        @Test
        void commitLeavesOtherPhasesAlone() {
            press("2+3=");

            engine.commitEntry();

            assertScreen("2 + 3 =", "5");
        }
    }

    @Nested
    @DisplayName("memento")
    class Memento {

        @Test
        void restoresASavedState() {
            press("5+3");
            EngineState saved = engine.saveState();
            press("c9q");

            engine.restoreState(saved);

            assertScreen("5 +", "3");
            press("=");
            assertScreen("5 + 3 =", "8");
        }

        @Test
        void restoresAnErrorState() {
            press("5/0=");
            EngineState saved = engine.saveState();
            press("c");

            engine.restoreState(saved);

            assertThat(engine.isError()).isTrue();
            assertScreen("5 ÷ 0 =", "Cannot divide by zero");
        }

        @Test
        void equalStatesAreEqual() {
            press("5+3");
            EngineState first = engine.saveState();
            press("b3");

            assertThat(engine.saveState()).isEqualTo(first);
        }

        @Test
        void rejectsNullState() {
            assertThatNullPointerException().isThrownBy(() -> engine.restoreState(null));
        }
    }
}
