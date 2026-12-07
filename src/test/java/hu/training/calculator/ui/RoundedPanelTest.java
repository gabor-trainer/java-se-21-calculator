package hu.training.calculator.ui;

import java.awt.FlowLayout;
import java.awt.image.BufferedImage;
import org.junit.jupiter.api.Test;

import static hu.training.calculator.ui.UiTestSupport.paint;
import static hu.training.calculator.ui.UiTestSupport.pixel;
import static org.assertj.core.api.Assertions.assertThat;

@OnEdt
class RoundedPanelTest {

    @Test
    void paintsABorderedRoundedSurface() {
        RoundedPanel panel = new RoundedPanel(new FlowLayout());

        BufferedImage image = paint(panel, 100, 60);

        assertThat(panel.isOpaque()).isFalse();
        assertThat(pixel(image, 50, 0)).isEqualTo(Theme.BORDER);
        assertThat(pixel(image, 50, 30)).isEqualTo(Theme.FLYOUT_BACKGROUND);
        assertThat(pixel(image, 0, 0).getAlpha()).isLessThan(255);
    }
}
