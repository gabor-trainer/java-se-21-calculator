package hu.training.calculator.ui;

import java.awt.Image;
import java.awt.image.BufferedImage;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@OnEdt
class AppIconTest {

    @Test
    void providesEverySize() {
        List<Image> images = AppIcon.images();

        assertThat(images).hasSameSizeAs(AppIcon.SIZES);
        for (int i = 0; i < images.size(); i++) {
            assertThat(images.get(i).getWidth(null)).isEqualTo(AppIcon.SIZES.get(i));
            assertThat(images.get(i).getHeight(null)).isEqualTo(AppIcon.SIZES.get(i));
        }
    }

    @Test
    void drawsACalculatorWithTransparentMargins() {
        BufferedImage image = AppIcon.draw(64);

        assertThat(image.getRGB(0, 32) >>> 24).as("left margin").isZero();
        assertThat(image.getRGB(32, 2) >>> 24).as("body").isEqualTo(255);
        assertThat(image.getRGB(52, 54)).as("accent key").isNotEqualTo(image.getRGB(18, 54));
    }
}
