package hu.training.calculator.core;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/**
 * Formats numbers for the display: digit grouping, the locale's decimal separator, rounding to
 * the 16 significant digits that fit, and scientific notation for very large or small values.
 */
public final class NumberFormatter {

    /** The number of significant digits the display shows and the keypad accepts. */
    public static final int MAX_DIGITS = 16;

    private static final MathContext DISPLAY_CONTEXT = new MathContext(MAX_DIGITS, RoundingMode.HALF_UP);
    private static final int GROUP_SIZE = 3;

    private final char decimalSeparator;
    private final char groupingSeparator;

    /**
     * Creates a formatter with explicit separators.
     *
     * @param decimalSeparator  the character between integer and fraction digits
     * @param groupingSeparator the character between groups of three integer digits
     */
    public NumberFormatter(char decimalSeparator, char groupingSeparator) {
        if (decimalSeparator == groupingSeparator) {
            throw new IllegalArgumentException("Decimal and grouping separators must differ");
        }
        this.decimalSeparator = decimalSeparator;
        this.groupingSeparator = groupingSeparator;
    }

    /**
     * Creates a formatter using the separators of a locale.
     *
     * @param locale the locale
     * @return the formatter
     */
    public static NumberFormatter forLocale(Locale locale) {
        DecimalFormatSymbols symbols = DecimalFormatSymbols.getInstance(locale);
        return new NumberFormatter(symbols.getDecimalSeparator(), symbols.getGroupingSeparator());
    }

    /**
     * Returns the decimal separator.
     *
     * @return the decimal separator
     */
    public char decimalSeparator() {
        return decimalSeparator;
    }

    /**
     * Formats a computed value.
     *
     * @param value the value
     * @return the display text, such as {@code 1 234,5}, {@code 1,5e+20} or {@code 1,e+16}
     */
    public String format(BigDecimal value) {
        BigDecimal rounded = value.round(DISPLAY_CONTEXT).stripTrailingZeros();
        if (rounded.signum() == 0) {
            return "0";
        }
        int exponent = rounded.precision() - rounded.scale() - 1;
        if (exponent >= MAX_DIGITS || rounded.scale() > MAX_DIGITS) {
            return scientific(rounded, exponent);
        }
        return group(rounded.toPlainString());
    }

    /**
     * Formats a number as typed, keeping a trailing decimal separator and trailing zeros.
     *
     * @param entry the raw entry, using {@code '.'} as decimal point, such as {@code -1234.50}
     * @return the display text, such as {@code -1 234,50}
     */
    public String formatEntry(String entry) {
        return group(entry);
    }

    private String scientific(BigDecimal value, int exponent) {
        String mantissa = value.movePointLeft(exponent).toPlainString();
        // Like the Windows calculator, scientific notation always shows the decimal separator.
        String pointedMantissa = mantissa.indexOf('.') < 0 ? mantissa + '.' : mantissa;
        return group(pointedMantissa) + 'e' + (exponent > 0 ? '+' : '-') + Math.abs(exponent);
    }

    private String group(String plain) {
        int signLength = plain.startsWith("-") ? 1 : 0;
        int point = plain.indexOf('.');
        int integerEnd = point < 0 ? plain.length() : point;
        StringBuilder text = new StringBuilder(plain.length() + plain.length() / GROUP_SIZE);
        text.append(plain, 0, signLength);
        for (int i = signLength; i < integerEnd; i++) {
            int remaining = integerEnd - i;
            if (i > signLength && remaining % GROUP_SIZE == 0) {
                text.append(groupingSeparator);
            }
            text.append(plain.charAt(i));
        }
        if (point >= 0) {
            text.append(decimalSeparator).append(plain, point + 1, plain.length());
        }
        return text.toString();
    }
}
