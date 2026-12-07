package hu.training.calculator.ui;

import java.awt.Color;
import java.awt.image.BufferedImage;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import javax.swing.plaf.metal.MetalLookAndFeel;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static hu.training.calculator.ui.UiTestSupport.count;
import static hu.training.calculator.ui.UiTestSupport.paint;
import static hu.training.calculator.ui.UiTestSupport.pixel;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

class KeyButtonTest {

    private static final int WIDTH = 76;
    private static final int HEIGHT = 47;

    @Test
    void requiresAStyle() {
        assertThatNullPointerException().isThrownBy(() -> new KeyButton(null));
    }

    @Test
    void neverTakesTheFocus() {
        KeyButton key = new KeyButton(ButtonStyle.DIGIT);

        assertThat(key.isFocusable()).isFalse();
        assertThat(key.isRolloverEnabled()).isTrue();
        assertThat(key.style()).isEqualTo(ButtonStyle.DIGIT);
    }

    @Test
    void keepsItsOwnPaintingWhenTheLookAndFeelChanges() throws UnsupportedLookAndFeelException {
        KeyButton key = new KeyButton(ButtonStyle.DIGIT);
        String original = UIManager.getLookAndFeel().getClass().getName();
        try {
            UIManager.setLookAndFeel(new MetalLookAndFeel());
            key.updateUI();
        } finally {
            setLookAndFeel(original);
        }

        assertThat(key.getUI()).isInstanceOf(KeyButtonUI.class);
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
    void paintsTextInTheForegroundColour() {
        KeyButton key = new KeyButton(ButtonStyle.DIGIT);
        key.setText("8");
        key.setFont(Theme.semibold(30));

        BufferedImage image = paint(key, WIDTH, HEIGHT);

        assertThat(count(image, Theme.TEXT)).isPositive();
    }

    @Test
    void paintsDisabledTextGreyedWithoutEmbossing() {
        KeyButton key = new KeyButton(ButtonStyle.FUNCTION);
        key.setText("%");
        key.setFont(Theme.semibold(30));
        key.setEnabled(false);

        BufferedImage image = paint(key, WIDTH, HEIGHT);

        assertThat(count(image, Theme.TEXT_DISABLED)).isPositive();
        assertThat(count(image, Color.WHITE)).isZero();
    }

    @Test
    void paintsIconsInTheForegroundColourEvenWhenPressed() {
        KeyButton key = new KeyButton(ButtonStyle.FUNCTION);
        key.setIcon(new VectorIcon(IconShape.PLUS));
        putInto(key, ButtonState.PRESSED);

        BufferedImage image = paint(key, WIDTH, HEIGHT, 4);

        assertThat(count(image, Theme.TEXT_PRESSED)).isPositive();
    }

    private static void putInto(KeyButton key, ButtonState state) {
        key.setEnabled(state != ButtonState.DISABLED);
        key.getModel().setRollover(state == ButtonState.HOVER);
        key.getModel().setArmed(state == ButtonState.PRESSED);
        key.getModel().setPressed(state == ButtonState.PRESSED);
    }

    private static void setLookAndFeel(String className) {
        try {
            UIManager.setLookAndFeel(className);
        } catch (ReflectiveOperationException | UnsupportedLookAndFeelException e) {
            throw new IllegalStateException(e);
        }
    }
}
