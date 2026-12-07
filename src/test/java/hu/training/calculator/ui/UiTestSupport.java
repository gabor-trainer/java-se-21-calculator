package hu.training.calculator.ui;

import hu.training.calculator.controller.CalculatorController;
import hu.training.calculator.controller.DisplayModel;
import hu.training.calculator.controller.HistoryItem;
import hu.training.calculator.core.NumberFormatter;

import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Graphics2D;
import java.awt.event.ActionEvent;
import java.awt.image.BufferedImage;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import javax.swing.Action;
import javax.swing.JComponent;
import javax.swing.KeyStroke;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Helpers for headless Swing tests: finding components by name, laying out and painting
 * component trees into images, and pressing key bindings.
 */
final class UiTestSupport {

    private UiTestSupport() {
    }

    static NumberFormatter formatter() {
        return new NumberFormatter(',', ' ');
    }

    static CalculatorController controller() {
        return CalculatorController.create(formatter());
    }

    static DisplayModel model(boolean error, List<String> memory) {
        return new DisplayModel("0", "", error, memory, List.of(), false, false);
    }

    static DisplayModel model(List<HistoryItem> history, boolean canUndo, boolean canRedo) {
        return new DisplayModel("0", "", false, List.of(), history, canUndo, canRedo);
    }

    static <T extends Component> T find(Container root, String name, Class<T> type) {
        Optional<Component> found = descendants(root).filter(c -> name.equals(c.getName())).findFirst();
        assertThat(found).as("component named %s", name).isPresent();
        return type.cast(found.get());
    }

    static boolean exists(Container root, String name) {
        return descendants(root).anyMatch(c -> name.equals(c.getName()));
    }

    static Stream<Component> descendants(Container root) {
        return Stream.of(root.getComponents()).flatMap(child -> child instanceof Container container
                ? Stream.concat(Stream.of(child), descendants(container))
                : Stream.of(child));
    }

    static void layout(Component component) {
        if (component instanceof Container container) {
            container.doLayout();
            for (Component child : container.getComponents()) {
                layout(child);
            }
        }
    }

    static BufferedImage paint(JComponent component, int width, int height) {
        return paint(component, width, height, 1);
    }

    /**
     * Paints at a display scale, as on a high-resolution screen, so that one-pixel lines cover
     * whole device pixels.
     */
    static BufferedImage paint(JComponent component, int width, int height, int scale) {
        component.setSize(width, height);
        layout(component);
        BufferedImage image = new BufferedImage(width * scale, height * scale, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        try {
            g.scale(scale, scale);
            component.paint(g);
        } finally {
            g.dispose();
        }
        return image;
    }

    static Color pixel(BufferedImage image, int x, int y) {
        return new Color(image.getRGB(x, y), true);
    }

    static long count(BufferedImage image, Color color) {
        long count = 0;
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                if (image.getRGB(x, y) == color.getRGB()) {
                    count++;
                }
            }
        }
        return count;
    }

    static void press(JComponent root, KeyStroke stroke) {
        Object actionName = root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).get(stroke);
        assertThat(actionName).as("binding of %s", stroke).isNotNull();
        Action action = root.getActionMap().get(actionName);
        assertThat(action).as("action %s", actionName).isNotNull();
        action.actionPerformed(new ActionEvent(root, ActionEvent.ACTION_PERFORMED, String.valueOf(actionName)));
    }

    static void type(JComponent root, String characters) {
        for (char character : characters.toCharArray()) {
            press(root, KeyStroke.getKeyStroke(character));
        }
    }
}
