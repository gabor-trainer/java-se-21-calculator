package hu.training.calculator.core;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

class NumberFormatterTest {

    private final NumberFormatter formatter = new NumberFormatter('.', ',');

    @ParameterizedTest(name = "{0} -> {1}")
    @CsvSource(delimiter = '|', value = {
            "0|0",
            "0.000|0",
            "-0|0",
            "7|7",
            "123|123",
            "1234|1,234",
            "123456|123,456",
            "-1234567.891|-1,234,567.891",
            "2.50|2.5",
            "0.001|0.001",
            "0.00000001234|0.00000001234",
            "0.1234567890123456789|0.1234567890123457",
            "0.6666666666666666666666666666666667|0.6666666666666667",
            "0.9999999999999999999999999999999999|1",
            "9999999999999999|9,999,999,999,999,999",
            "10000000000000000|1.e+16",
            "150000000000000000000|1.5e+20",
            "-1234567890123456789|-1.234567890123457e+18",
            "0.0000000000000001|0.0000000000000001",
            "0.00000000000000001|1.e-17",
            "0.00000003333333333333333333|3.333333333333333e-8"
    })
    void formatsComputedValues(String value, String expected) {
        assertThat(formatter.format(new BigDecimal(value))).isEqualTo(expected);
    }

    @ParameterizedTest(name = "{0} -> {1}")
    @CsvSource(delimiter = '|', value = {
            "0|0",
            "5.|5.",
            "-0.|-0.",
            "1234.50|1,234.50",
            "-1234567|-1,234,567"
    })
    void formatsEntriesAsTyped(String entry, String expected) {
        assertThat(formatter.formatEntry(entry)).isEqualTo(expected);
    }

    @Test
    void usesTheConfiguredSeparators() {
        NumberFormatter hungarian = new NumberFormatter(',', ' ');

        assertThat(hungarian.format(new BigDecimal("1234567.25"))).isEqualTo("1 234 567,25");
        assertThat(hungarian.format(new BigDecimal("1.5e20"))).isEqualTo("1,5e+20");
        assertThat(hungarian.format(new BigDecimal("1e20"))).isEqualTo("1,e+20");
        assertThat(hungarian.decimalSeparator()).isEqualTo(',');
    }

    @Test
    void takesSeparatorsFromLocale() {
        Locale locale = Locale.forLanguageTag("hu-HU");
        DecimalFormatSymbols symbols = DecimalFormatSymbols.getInstance(locale);

        NumberFormatter localized = NumberFormatter.forLocale(locale);

        assertThat(localized.decimalSeparator()).isEqualTo(symbols.getDecimalSeparator());
        assertThat(localized.format(new BigDecimal("1000.5")))
                .isEqualTo("1" + symbols.getGroupingSeparator() + "000" + symbols.getDecimalSeparator() + "5");
    }

    @Test
    void rejectsIdenticalSeparators() {
        assertThatIllegalArgumentException().isThrownBy(() -> new NumberFormatter('.', '.'));
    }
}
