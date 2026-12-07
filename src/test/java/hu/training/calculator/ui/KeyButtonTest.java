package hu.training.calculator.ui;

import java.awt.Color;
import java.awt.image.BufferedImage;
import javax.swing.JLabel;
import javax.swing.LookAndFeel;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import javax.swing.plaf.metal.MetalLookAndFeel;
import javax.swing.plaf.nimbus.NimbusLookAndFeel;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static hu.training.calculator.ui.UiTestSupport.count;
import static hu.training.calculator.ui.UiTestSupport.paint;
import static hu.training.calculator.ui.UiTestSupport.pixel;
import static hu.training.calculator.ui.UiTestSupport.samePixels;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

@OnEdt
class KeyButtonTest {

    private static final int WIDTH = 76;
    private static final int HEIGHT = 47;

    @Test
    void requiresAStyle() {
        assertThatNullPointerException().isThrownBy(() -> new KeyButton(null));
    }

    @Test
    void neverTakesTheFocusButShowsRollover() {
        KeyButton key = new KeyButton(ButtonStyle.DIGIT);

        assertThat(key.isFocusable()).isFalse();
        assertThat(key.isRolloverEnabled()).isTrue();
        assertThat(key.style()).isEqualTo(ButtonStyle.DIGIT);
    }

    @Test
    void looksTheSameUnderAnyLookAndFeel() throws UnsupportedLookAndFeelException {
        LookAndFeel original = UIManager.getLookAndFeel();
        try {
            UIManager.setLookAndFeel(new MetalLookAndFeel());
            BufferedImage metal = paintKey();
            UIManager.setLookAndFeel(new NimbusLookAndFeel());
            BufferedImage nimbus = paintKey();

            assertThat(samePixels(metal, nimbus)).isTrue();
        } finally {
            UIManager.setLookAndFeel(original);
        }
    }

    @Test
    void foregroundFollowsTheState() {
        KeyButton key = new KeyButton(ButtonStyle.ACCENT);
        assertThat(key.getForeground()).isEqualTo(Theme.TEXT_ON_ACCENT);

        key.getModel().setArmed(true);
        key.getModel().setPressed(true);
        assertThat(key.state()).isEqualTo(ButtonState.PRESSED);
        assertThat(key.getForeground()).isEqualTo(Theme.TEXT_ON_ACCENT_PRESSED);

        KeyButton digit = new KeyButton(ButtonStyle.DIGIT);
        digit.setEnabled(false);
        assertThat(digit.getForeground()).isEqualTo(Theme.TEXT_DISABLED);
    }

    @Test
    void childLabelsCanFollowTheState() {
        KeyButton key = new KeyButton(ButtonStyle.FLAT);
        JLabel label = new JLabel("Ctrl+Z");

        key.followState(label, Theme.SECONDARY_TEXT);
        assertThat(label.getForeground()).isEqualTo(Theme.TEXT_SECONDARY);

        key.setEnabled(false);
        assertThat(label.getForeground()).isEqualTo(Theme.TEXT_DISABLED);
    }

    @ParameterizedTest
    @EnumSource(ButtonStyle.class)
    void paintsTheBackgroundOfEveryState(ButtonStyle style) {
        for (ButtonState state : ButtonState.values()) {
            KeyButton key = new KeyButton(style);
            key.setText("7");
            putInto(key, state);

            BufferedImage image = paint(key, WIDTH, HEIGHT);

            assertThat(key.state()).isEqualTo(state);
            Color expected = style.background().get(state);
            assertThat(pixel(image, 4, HEIGHT / 2)).as("%s %s", style, state)
                    .isEqualTo(expected.getAlpha() == 0 ? Theme.TRANSPARENT : expected);
        }
    }

    @Test
    void paintsTheBorderWithADarkerBottomEdge() {
        KeyButton key = new KeyButton(ButtonStyle.FUNCTION);

        BufferedImage image = paint(key, WIDTH, HEIGHT);

        assertThat(pixel(image, WIDTH / 2, 0)).isEqualTo(Theme.BORDER);
        assertThat(pixel(image, WIDTH / 2, HEIGHT - 1)).isEqualTo(Theme.BORDER_BOTTOM);
        assertThat(pixel(image, 0, 0).getAlpha()).as("rounded corner").isLessThan(255);
    }

    @Test
    void paintsDisabledTextGreyedWithoutEmbossing() {
        KeyButton key = new KeyButton(ButtonStyle.FUNCTION);
        key.setText("%");
        key.setFont(Theme.semibold(30));
        key.setEnabled(false);

        BufferedImage image = paint(key, WIDTH, HEIGHT);

        assertThat(count(image, Theme.TEXT_DISABLED)).isPositive();
        assertThat(count(image, Color.WHITE)).as("no embossed highlight").isZero();
    }

    @Test
    void paintsIconsInTheForegroundColourWithoutShiftingThemWhenPressed() {
        KeyButton key = new KeyButton(ButtonStyle.FUNCTION);
        key.setIcon(new VectorIcon(IconShape.MINUS));
        BufferedImage normal = paint(key, WIDTH, HEIGHT, 4);
        putInto(key, ButtonState.PRESSED);

        BufferedImage pressed = paint(key, WIDTH, HEIGHT, 4);

        assertThat(count(pressed, Theme.TEXT_PRESSED)).isEqualTo(count(normal, Theme.TEXT));
        int middle = ((HEIGHT - Theme.ICON_SIZE) / 2 + Theme.ICON_SIZE / 2) * 4;
        assertThat(pixel(pressed, WIDTH * 2, middle)).isEqualTo(Theme.TEXT_PRESSED);
        assertThat(pixel(normal, WIDTH * 2, middle)).isEqualTo(Theme.TEXT);
    }

    private static BufferedImage paintKey() {
        KeyButton key = new KeyButton(ButtonStyle.DIGIT);
        key.setText("8");
        key.getModel().setRollover(true);
        return paint(key, WIDTH, HEIGHT);
    }

    private static void putInto(KeyButton key, ButtonState state) {
        key.setEnabled(state != ButtonState.DISABLED);
        key.getModel().setRollover(state == ButtonState.HOVER);
        key.getModel().setArmed(state == ButtonState.PRESSED);
        key.getModel().setPressed(state == ButtonState.PRESSED);
    }
}
