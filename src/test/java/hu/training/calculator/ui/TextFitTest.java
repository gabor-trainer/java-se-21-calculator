package hu.training.calculator.ui;

import java.awt.Font;
import java.awt.FontMetrics;
import javax.swing.JLabel;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class TextFitTest {

    private final JLabel host = new JLabel();
    private final Font font = Theme.semibold(46);

    @Test
    void keepsTheFullSizeWhenTheTextFits() {
        assertThat(TextFit.shrink("0", font, 12, 300, host::getFontMetrics).getSize2D()).isEqualTo(46f);
    }

    @Test
    void shrinksUntilTheTextFits() {
        String text = "1 234 567 890 123 456";

        Font fitted = TextFit.shrink(text, font, 12, 296, host::getFontMetrics);

        assertThat(fitted.getSize2D()).isBetween(13f, 45f);
        assertThat(host.getFontMetrics(fitted).stringWidth(text)).isLessThanOrEqualTo(296);
        assertThat(host.getFontMetrics(fitted.deriveFont(fitted.getSize2D() + 1)).stringWidth(text))
                .isGreaterThan(296);
    }

    @Test
    void stopsAtTheMinimumSize() {
        assertThat(TextFit.shrink("Cannot divide by zero", font, 12, 10, host::getFontMetrics).getSize2D())
                .isEqualTo(12f);
    }

    @Test
    void keepsTextThatFits() {
        FontMetrics metrics = host.getFontMetrics(Theme.regular(14));

        assertThat(TextFit.keepEnd("5 + 3 =", 300, metrics)).isEqualTo("5 + 3 =");
    }

    @Test
    void dropsTheStartOfLongText() {
        FontMetrics metrics = host.getFontMetrics(Theme.regular(14));
        String text = "sqr(sqr(sqr(sqr(sqr(12345678)))))";

        String shown = TextFit.keepEnd(text, 100, metrics);

        assertThat(shown).startsWith(TextFit.ELLIPSIS);
        assertThat(text).endsWith(shown.substring(1));
        assertThat(metrics.stringWidth(shown)).isLessThanOrEqualTo(100);
    }

    @Test
    void leavesOnlyTheEllipsisWhenNothingFits() {
        FontMetrics metrics = host.getFontMetrics(Theme.regular(14));

        assertThat(TextFit.keepEnd("12345", 1, metrics)).isEqualTo(TextFit.ELLIPSIS);
    }
}
