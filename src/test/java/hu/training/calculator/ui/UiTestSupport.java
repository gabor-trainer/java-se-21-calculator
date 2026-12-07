package hu.training.calculator.ui;

import hu.training.calculator.controller.CalculatorController;
import hu.training.calculator.controller.DisplayModel;
import hu.training.calculator.controller.HistoryItem;
import hu.training.calculator.core.NumberFormatter;

import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import javax.swing.Action;
import javax.swing.JComponent;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Helpers for headless Swing tests: finding components by name, laying out and painting
 * component trees into images, and simulating the keyboard and the mouse.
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

    static boolean samePixels(BufferedImage first, BufferedImage second) {
        for (int y = 0; y < first.getHeight(); y++) {
            for (int x = 0; x < first.getWidth(); x++) {
                if (first.getRGB(x, y) != second.getRGB(x, y)) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * Strikes a key as the keyboard does: a pressed, a typed (if the key produces a character)
     * and a released event, each resolved against the window bindings of the root.
     */
    static void strike(JComponent root, int keyCode, int modifiers, char character) {
        dispatch(root, new KeyEvent(root, KeyEvent.KEY_PRESSED, 0, modifiers, keyCode, character));
        if (character != KeyEvent.CHAR_UNDEFINED) {
            dispatch(root, new KeyEvent(root, KeyEvent.KEY_TYPED, 0, modifiers, KeyEvent.VK_UNDEFINED,
                    character));
        }
        dispatch(root, new KeyEvent(root, KeyEvent.KEY_RELEASED, 0, modifiers, keyCode, character));
    }

    /** Strikes a key that is used without modifiers, with the character it produces, if any. */
    static void strike(JComponent root, int keyCode) {
        char character = switch (keyCode) {
            case KeyEvent.VK_ENTER -> '\n';
            case KeyEvent.VK_BACK_SPACE -> '\b';
            case KeyEvent.VK_ESCAPE -> (char) 0x1B;
            case KeyEvent.VK_DELETE -> (char) 0x7F;
            default -> KeyEvent.CHAR_UNDEFINED;
        };
        strike(root, keyCode, 0, character);
    }

    /** Strikes a Ctrl shortcut, which types a control character. */
    static void ctrl(JComponent root, int letterKeyCode) {
        strike(root, letterKeyCode, KeyEvent.CTRL_DOWN_MASK, (char) (letterKeyCode - 'A' + 1));
    }

    /** Types text on the main keyboard. */
    static void type(JComponent root, String characters) {
        for (char character : characters.toCharArray()) {
            strike(root, KeyEvent.getExtendedKeyCodeForChar(character), 0, character);
        }
    }

    /**
     * Resolves a key event against the window bindings of the root the way
     * {@code JComponent.processKeyBindings} does: typed events match on the character alone,
     * pressed and released events on the key code and the modifiers.
     *
     * @return whether an action was performed
     */
    static boolean dispatch(JComponent root, KeyEvent event) {
        KeyStroke stroke = event.getID() == KeyEvent.KEY_TYPED
                ? KeyStroke.getKeyStroke(event.getKeyChar())
                : KeyStroke.getKeyStroke(event.getKeyCode(), event.getModifiersEx(),
                        event.getID() == KeyEvent.KEY_RELEASED);
        Object actionName = root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).get(stroke);
        if (actionName == null) {
            return false;
        }
        Action action = root.getActionMap().get(actionName);
        return SwingUtilities.notifyAction(action, stroke, event, root, event.getModifiersEx());
    }

    /** Presses the mouse on a component, as the first half of a click. */
    static void pressMouse(Component component) {
        component.dispatchEvent(new MouseEvent(component, MouseEvent.MOUSE_PRESSED, 0,
                MouseEvent.BUTTON1_DOWN_MASK, 1, 1, 1, 1, 1, false, MouseEvent.BUTTON1));
    }
}
