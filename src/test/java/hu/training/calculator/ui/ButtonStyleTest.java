package hu.training.calculator.ui;

import java.awt.Color;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ButtonStyleTest {

    @Test
    void digitKeysAreWhiteAndFunctionKeysLightGrey() {
        assertThat(ButtonStyle.DIGIT.background().normal()).isEqualTo(Color.WHITE);
        assertThat(ButtonStyle.FUNCTION.background().normal()).isEqualTo(new Color(0xF9F9F9));
        assertThat(ButtonStyle.DIGIT.border()).isEqualTo(Theme.BORDER);
        assertThat(ButtonStyle.DIGIT.bottomBorder()).isEqualTo(Theme.BORDER_BOTTOM);
    }

    @Test
    void accentKeyHasWhiteTextAndNoBorder() {
        assertThat(ButtonStyle.ACCENT.background().normal()).isEqualTo(new Color(0x1D6978));
        assertThat(ButtonStyle.ACCENT.foreground().normal()).isEqualTo(Color.WHITE);
        assertThat(ButtonStyle.ACCENT.border().getAlpha()).isZero();
    }

    @Test
    void flatButtonsOnlyShowAHoverBackground() {
        assertThat(ButtonStyle.FLAT.background().normal().getAlpha()).isZero();
        assertThat(ButtonStyle.FLAT.background().hover().getAlpha()).isPositive();
        assertThat(ButtonStyle.FLAT.bottomBorder().getAlpha()).isZero();
    }

    @Test
    void disabledTextIsGreyedInEveryNeutralStyle() {
        for (ButtonStyle style : new ButtonStyle[] {ButtonStyle.DIGIT, ButtonStyle.FUNCTION, ButtonStyle.FLAT}) {
            assertThat(style.foreground().disabled()).isEqualTo(Theme.TEXT_DISABLED);
            assertThat(style.foreground().pressed()).isEqualTo(Theme.TEXT_PRESSED);
        }
    }
}
