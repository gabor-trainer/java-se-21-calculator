package hu.training.calculator.ui;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import javax.swing.JLabel;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static hu.training.calculator.ui.UiTestSupport.count;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

class VectorIconTest {

    private static final Color INK = new Color(0x123456);

    @ParameterizedTest
    @EnumSource(IconShape.class)
    void drawsEveryShapeInTheForegroundColour(IconShape shape) {
        VectorIcon icon = new VectorIcon(shape);
        JLabel host = new JLabel();
        host.setForeground(INK);
        BufferedImage image = new BufferedImage(80, 80, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        g.scale(4, 4);
        icon.paintIcon(host, g, 2, 2);
        g.dispose();

        assertThat(count(image, INK)).isPositive();
        assertThat(image.getRGB(0, 0)).as("drawn at the offset").isZero();
        assertThat(icon.shape()).isEqualTo(shape);
    }

    @Test
    void hasTheRequestedSize() {
        assertThat(new VectorIcon(IconShape.TRASH, 10).getIconWidth()).isEqualTo(10);
        assertThat(new VectorIcon(IconShape.TRASH, 10).getIconHeight()).isEqualTo(10);
        assertThat(new VectorIcon(IconShape.TRASH).getIconWidth()).isEqualTo(Theme.ICON_SIZE);
    }

    @Test
    void rejectsInvalidArguments() {
        assertThatNullPointerException().isThrownBy(() -> new VectorIcon(null, 16));
        assertThatIllegalArgumentException().isThrownBy(() -> new VectorIcon(IconShape.PLUS, 0));
    }
}
