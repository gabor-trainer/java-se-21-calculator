package hu.training.calculator.ui;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.List;
import javax.swing.JLabel;
import org.junit.jupiter.api.Test;

import static hu.training.calculator.ui.UiTestSupport.count;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

@OnEdt
class FormulaIconTest {

    private static final float SIZE = 30;

    @Test
    void raisesSuperscriptsAndLowersSubscripts() {
        assertThat(FormulaIcon.superscript("2", SIZE).rise()).isPositive();
        assertThat(FormulaIcon.subscript("-", SIZE).rise()).isNegative();
        assertThat(FormulaIcon.normal("/", SIZE).rise()).isZero();
        assertThat(FormulaIcon.superscript("2", SIZE).font().getSize2D()).isLessThan(SIZE);
        assertThat(FormulaIcon.variable("x", SIZE).font().isItalic()).isTrue();
        assertThat(FormulaIcon.variable("x", SIZE).text()).isEqualTo("x");
    }

    @Test
    void isAsWideAsItsRunsAndAsHighAsItsBaseFont() {
        FormulaIcon single = new FormulaIcon(Theme.regular(SIZE), List.of(FormulaIcon.normal("x", SIZE)));
        FormulaIcon pair = new FormulaIcon(Theme.regular(SIZE),
                List.of(FormulaIcon.normal("x", SIZE), FormulaIcon.normal("x", SIZE)));

        assertThat(pair.getIconWidth()).isBetween(2 * single.getIconWidth() - 2, 2 * single.getIconWidth());
        assertThat(single.getIconHeight()).isGreaterThan((int) SIZE);
    }

    @Test
    void paintsInTheForegroundColour() {
        Color ink = new Color(0x654321);
        FormulaIcon icon = new FormulaIcon(Theme.regular(SIZE),
                List.of(FormulaIcon.variable("x", SIZE), FormulaIcon.superscript("2", SIZE)));
        JLabel host = new JLabel();
        host.setForeground(ink);
        BufferedImage image = new BufferedImage(icon.getIconWidth(), icon.getIconHeight(),
                BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        icon.paintIcon(host, g, 0, 0);
        g.dispose();

        assertThat(count(image, ink)).isPositive();
    }

    @Test
    void runsRequireTextAndFont() {
        assertThatNullPointerException().isThrownBy(() -> new FormulaIcon.Run(null, Theme.regular(SIZE), 0));
        assertThatNullPointerException().isThrownBy(() -> new FormulaIcon.Run("x", null, 0));
    }
}
