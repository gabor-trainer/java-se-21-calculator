package hu.training.calculator.core;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;

/**
 * Shared numeric policy: working precision and the representable range.
 *
 * <p>Calculations run with 34 significant digits, well beyond the 16 shown on the display, so
 * results such as {@code 1 / 3 * 3} display as {@code 1}. Values are kept without trailing zeros,
 * so equal numbers have equal representations.
 */
public final class Arithmetic {

    /** Precision used for every intermediate result. */
    public static final MathContext CONTEXT = new MathContext(34, RoundingMode.HALF_EVEN);

    /** Results whose magnitude reaches this bound overflow. */
    static final BigDecimal OVERFLOW_BOUND = BigDecimal.ONE.scaleByPowerOfTen(10_000);

    /** Results whose magnitude is below this bound are flushed to zero. */
    static final BigDecimal UNDERFLOW_BOUND = BigDecimal.ONE.scaleByPowerOfTen(-10_000);

    /**
     * A sum smaller than its operands by this many orders of magnitude is only rounding noise
     * left over from the working precision, such as {@code 1 / 3 * 3 - 1}, and is taken as zero.
     */
    static final int CANCELLATION_DIGITS = CONTEXT.getPrecision() - 2;

    private static final BigDecimal ONE_HUNDRED = BigDecimal.valueOf(100);

    private Arithmetic() {
    }

    /**
     * Rounds a value to the working precision and checks that it is within range.
     *
     * @param value the raw value
     * @return the rounded value without trailing zeros, or zero if its magnitude is too small to
     *         represent
     * @throws CalculationException with {@link ErrorKind#OVERFLOW} if the value is too large
     */
    public static BigDecimal normalize(BigDecimal value) {
        BigDecimal rounded = value.round(CONTEXT);
        BigDecimal magnitude = rounded.abs();
        if (magnitude.compareTo(OVERFLOW_BOUND) >= 0) {
            throw new CalculationException(ErrorKind.OVERFLOW);
        }
        if (rounded.signum() == 0 || magnitude.compareTo(UNDERFLOW_BOUND) < 0) {
            return BigDecimal.ZERO;
        }
        return rounded.stripTrailingZeros();
    }

    /**
     * Adds two values, treating a result that is only rounding noise as zero.
     *
     * @param left  the first value
     * @param right the second value
     * @return the normalized sum
     * @throws CalculationException with {@link ErrorKind#OVERFLOW} if the sum is too large
     */
    public static BigDecimal add(BigDecimal left, BigDecimal right) {
        BigDecimal sum = left.add(right, CONTEXT);
        BigDecimal largestOperand = left.abs().max(right.abs());
        if (sum.abs().compareTo(largestOperand.movePointLeft(CANCELLATION_DIGITS)) < 0) {
            return BigDecimal.ZERO;
        }
        return normalize(sum);
    }

    /**
     * Divides a value by one hundred.
     *
     * @param value the value
     * @return {@code value / 100}
     */
    public static BigDecimal percent(BigDecimal value) {
        return normalize(value.divide(ONE_HUNDRED, CONTEXT));
    }
}
