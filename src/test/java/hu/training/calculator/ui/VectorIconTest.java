package hu.training.calculator.ui;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JLabel;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static hu.training.calculator.ui.UiTestSupport.count;
import static hu.training.calculator.ui.UiTestSupport.samePixels;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

@OnEdt
class VectorIconTest {

    private static final Color INK = new Color(0x123456);
    private static final int SCALE = 4;
    private static final int OFFSET = 2;

    @ParameterizedTest
    @EnumSource(IconShape.class)
    void drawsEveryShapeInTheForegroundColourInsideItsBounds(IconShape shape) {
        BufferedImage image = render(new VectorIcon(shape), 20);

        assertThat(count(image, INK)).isPositive();
        int inside = OFFSET * SCALE;
        int outside = (OFFSET + Theme.ICON_SIZE) * SCALE;
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                boolean within = x >= inside && x < outside && y >= inside && y < outside;
                if (!within) {
                    assertThat(image.getRGB(x, y)).as("%s at %d,%d", shape, x, y).isZero();
                }
            }
        }
        assertThat(new VectorIcon(shape).shape()).isEqualTo(shape);
    }

    @Test
    void everyShapeLooksDifferent() {
        List<BufferedImage> images = new ArrayList<>();
        for (IconShape shape : IconShape.values()) {
            images.add(render(new VectorIcon(shape), 20));
        }
        for (int i = 0; i < images.size(); i++) {
            for (int j = i + 1; j < images.size(); j++) {
                assertThat(samePixels(images.get(i), images.get(j)))
                        .as("%s vs %s", IconShape.values()[i], IconShape.values()[j]).isFalse();
            }
        }
    }

    @Test
    void linesStayOneLogicalPixelWideAtAnySize() {
        long small = count(render(new VectorIcon(IconShape.MINUS, 16), 20), INK);
        long large = count(render(new VectorIcon(IconShape.MINUS, 32), 36), INK);

        assertThat(large).as("twice as long, equally thick").isBetween(small * 2 - 8, small * 2 + 8);
    }

    @Test
    void reportsItsSize() {
        assertThat(new VectorIcon(IconShape.TRASH, 10).getIconWidth()).isEqualTo(10);
        assertThat(new VectorIcon(IconShape.TRASH, 10).getIconHeight()).isEqualTo(10);
        assertThat(new VectorIcon(IconShape.TRASH).getIconWidth()).isEqualTo(Theme.ICON_SIZE);
    }

    @Test
    void rejectsInvalidArguments() {
        assertThatNullPointerException().isThrownBy(() -> new VectorIcon(null, 16));
        assertThatIllegalArgumentException().isThrownBy(() -> new VectorIcon(IconShape.PLUS, 0));
    }

    private static BufferedImage render(VectorIcon icon, int canvas) {
        JLabel host = new JLabel();
        host.setForeground(INK);
        BufferedImage image = new BufferedImage(canvas * SCALE, canvas * SCALE, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        g.scale(SCALE, SCALE);
        icon.paintIcon(host, g, OFFSET, OFFSET);
        g.dispose();
        return image;
    }
}
