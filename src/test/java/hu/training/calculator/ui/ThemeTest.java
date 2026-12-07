package hu.training.calculator.ui;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ThemeTest {

    @Test
    void providesFontsOfTheRequestedSize() {
        assertThat(Theme.regular(17).getSize2D()).isEqualTo(17f);
        assertThat(Theme.semibold(46).getSize2D()).isEqualTo(46f);
        assertThat(Theme.variable(19).getSize2D()).isEqualTo(19f);
        assertThat(Theme.variable(19).isItalic()).isTrue();
    }

    @Test
    void semiboldIsHeavierOrADedicatedFace() {
        assertThat(Theme.semibold(20).isBold() || Theme.semibold(20).getFamily().contains("Semibold")
                || !Theme.semibold(20).getFamily().equals(Theme.regular(20).getFamily())).isTrue();
    }

    @Test
    void keypadMetricsAddUpToTheWindowLayout() {
        int top = Theme.HEADER_HEIGHT + Theme.DISPLAY_HEIGHT + Theme.MEMORY_ROW_HEIGHT + Theme.KEY_GAP;
        assertThat(top).isEqualTo(171);
        assertThat(Theme.TRANSPARENT.getAlpha()).isZero();
    }
}
