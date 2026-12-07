package hu.training.calculator.ui;

import java.awt.Color;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@OnEdt
class ButtonStyleTest {

    @Test
    void digitKeysAreWhiteAndFunctionKeysLightGrey() {
        assertThat(ButtonStyle.DIGIT.background().normal()).isEqualTo(Theme.DIGIT_KEY);
        assertThat(ButtonStyle.FUNCTION.background().normal()).isEqualTo(Theme.FUNCTION_KEY);
        assertThat(ButtonStyle.FUNCTION.background().normal()).isNotEqualTo(Theme.DIGIT_KEY);
        assertThat(ButtonStyle.DIGIT.border()).isEqualTo(Theme.BORDER);
        assertThat(ButtonStyle.DIGIT.bottomBorder()).isEqualTo(Theme.BORDER_BOTTOM);
    }

    @Test
    void hoverAndPressDarkenNeutralKeys() {
        for (ButtonStyle style : new ButtonStyle[] {ButtonStyle.DIGIT, ButtonStyle.FUNCTION}) {
            StateColors fill = style.background();
            assertThat(brightness(fill.hover())).as("%s hover", style).isLessThan(brightness(fill.normal()));
            assertThat(brightness(fill.pressed())).as("%s pressed", style).isLessThan(brightness(fill.hover()));
            assertThat(fill.disabled()).isEqualTo(fill.normal());
        }
    }

    @Test
    void accentKeyHasWhiteTextAndNoBorder() {
        assertThat(ButtonStyle.ACCENT.background().normal()).isEqualTo(Theme.ACCENT);
        assertThat(brightness(ButtonStyle.ACCENT.background().hover())).isGreaterThan(brightness(Theme.ACCENT));
        assertThat(ButtonStyle.ACCENT.foreground()).isEqualTo(Theme.ACCENT_TEXT);
        assertThat(ButtonStyle.ACCENT.border().getAlpha()).isZero();
    }

    @Test
    void flatButtonsOnlyShowAHoverBackground() {
        assertThat(ButtonStyle.FLAT.background().normal().getAlpha()).isZero();
        assertThat(ButtonStyle.FLAT.background().hover().getAlpha()).isPositive();
        assertThat(ButtonStyle.FLAT.border().getAlpha()).isZero();
        assertThat(ButtonStyle.FLAT.bottomBorder().getAlpha()).isZero();
    }

    @Test
    void neutralStylesShareThePrimaryTextColours() {
        assertThat(ButtonStyle.DIGIT.foreground()).isEqualTo(Theme.PRIMARY_TEXT);
        assertThat(ButtonStyle.FUNCTION.foreground()).isEqualTo(Theme.PRIMARY_TEXT);
        assertThat(ButtonStyle.FLAT.foreground()).isEqualTo(Theme.PRIMARY_TEXT);
    }

    private static int brightness(Color color) {
        return color.getRed() + color.getGreen() + color.getBlue();
    }
}
