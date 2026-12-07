package hu.training.calculator.ui;

import hu.training.calculator.controller.DisplayModel;

import java.awt.Font;
import java.util.List;
import javax.swing.JLabel;
import org.junit.jupiter.api.Test;

import static hu.training.calculator.ui.UiTestSupport.find;
import static hu.training.calculator.ui.UiTestSupport.paint;
import static org.assertj.core.api.Assertions.assertThat;

@OnEdt
class DisplayPanelTest {

    private static final int WIDTH = Theme.CONTENT_WIDTH;

    private final DisplayPanel panel = new DisplayPanel();
    private final JLabel value = find(panel, "display.value", JLabel.class);
    private final JLabel expression = find(panel, "display.expression", JLabel.class);

    @Test
    void startsWithZeroInTheLargeFont() {
        assertThat(value.getText()).isEqualTo("0");
        assertThat(value.getFont().getSize2D()).isEqualTo(Theme.DISPLAY_FONT_SIZE);
        assertThat(panel.getPreferredSize().height).isEqualTo(Theme.DISPLAY_HEIGHT);
    }

    @Test
    void showsTheModel() {
        panel.setSize(WIDTH, Theme.DISPLAY_HEIGHT);

        panel.update(display("1 234,5", "1 234,5 +"));

        assertThat(value.getText()).isEqualTo("1 234,5");
        assertThat(expression.getText()).isEqualTo("1 234,5 +");
        assertThat(value.getFont().getSize2D()).isEqualTo(Theme.DISPLAY_FONT_SIZE);
    }

    @Test
    void waitsForAWidthBeforeFitting() {
        String longExpression = "sqr(".repeat(20) + "3" + ")".repeat(20);

        panel.update(display("9 999 999 999 999 999", longExpression));

        assertThat(value.getFont().getSize2D()).isEqualTo(Theme.DISPLAY_FONT_SIZE);
        assertThat(expression.getText()).isEqualTo(longExpression);
    }

    @Test
    void shrinksLongNumbersToFitTheWidth() {
        panel.setSize(WIDTH, Theme.DISPLAY_HEIGHT);

        panel.update(display("9 999 999 999 999 999", ""));

        assertThat(value.getFont().getSize2D()).isLessThan(Theme.DISPLAY_FONT_SIZE);
        int available = WIDTH - 2 * Theme.DISPLAY_SIDE_PADDING;
        assertThat(value.getFontMetrics(value.getFont()).stringWidth(value.getText()))
                .isLessThanOrEqualTo(available);
    }

    @Test
    void keepsTheFontWhenTheSizeStaysTheSame() {
        panel.setSize(WIDTH, Theme.DISPLAY_HEIGHT);
        panel.update(display("12", ""));
        Font font = value.getFont();

        panel.update(display("123", ""));

        assertThat(value.getFont()).isSameAs(font);
    }

    @Test
    void refitsWhenResized() {
        panel.update(display("123 456 789", ""));

        paint(panel, 140, Theme.DISPLAY_HEIGHT);
        float narrow = value.getFont().getSize2D();
        paint(panel, WIDTH, Theme.DISPLAY_HEIGHT);

        assertThat(narrow).isLessThan(Theme.DISPLAY_FONT_SIZE);
        assertThat(value.getFont().getSize2D()).isEqualTo(Theme.DISPLAY_FONT_SIZE);
    }

    @Test
    void keepsTheEndOfALongExpression() {
        panel.setSize(WIDTH, Theme.DISPLAY_HEIGHT);
        String longExpression = "sqr(".repeat(20) + "3" + ")".repeat(20);

        panel.update(display("43 046 721", longExpression));

        assertThat(expression.getText()).startsWith(TextFit.ELLIPSIS).endsWith(")))");
    }

    private static DisplayModel display(String display, String expression) {
        return new DisplayModel(display, expression, false, List.of(), List.of(), false, false);
    }
}
