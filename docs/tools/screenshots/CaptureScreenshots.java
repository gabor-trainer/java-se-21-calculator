import hu.training.calculator.controller.CalculatorController;
import hu.training.calculator.core.NumberFormatter;
import hu.training.calculator.ui.CalculatorPanel;

import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import javax.imageio.ImageIO;
import javax.swing.AbstractButton;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;

/**
 * Renders the calculator window content into PNG images for the user manual.
 *
 * <p>The tool only uses the compiled application; it never changes it. Every scenario starts a
 * fresh calculator and drives it by clicking its buttons, found by component name, exactly as a
 * user would.
 *
 * <p>Usage, from the project root, after {@code mvnw package}:
 * <pre>java -cp target/calculator-1.0.0-SNAPSHOT.jar docs/tools/screenshots/CaptureScreenshots.java docs/kezikonyv/kepek</pre>
 */
public final class CaptureScreenshots {

    private static final int SCALE = 2;
    private static final Color FRAME = new Color(0xBDBDBD);

    private CaptureScreenshots() {
    }

    public static void main(String[] args) throws Exception {
        Path target = Path.of(args.length > 0 ? args[0] : "docs/kezikonyv/kepek");
        Files.createDirectories(target);
        SwingUtilities.invokeAndWait(() -> {
            capture(target, "kezdokepernyo", panel -> { });
            capture(target, "folyamatban-levo-muvelet", panel ->
                    click(panel, "key.1", "key.2", "key.3", "key.4", "key.decimal", "key.5", "key.add",
                            "key.6", "key.7", "key.8"));
            capture(target, "eredmeny", panel ->
                    click(panel, "key.1", "key.2", "key.3", "key.4", "key.decimal", "key.5", "key.add",
                            "key.6", "key.7", "key.8", "key.equals"));
            capture(target, "fuggveny-a-kifejezessorban", panel ->
                    click(panel, "key.5", "key.add", "key.3", "key.square", "key.squareRoot"));
            capture(target, "hibauzenet", panel ->
                    click(panel, "key.5", "key.divide", "key.0", "key.equals"));
            capture(target, "tudomanyos-jeloles", panel -> {
                for (int i = 0; i < 16; i++) {
                    click(panel, "key.9");
                }
                click(panel, "key.add", "key.1", "key.equals");
            });
            capture(target, "memorialista", panel -> {
                click(panel, "key.2", "key.5", "memory.store");
                click(panel, "key.1", "key.0", "key.0", "memory.store");
                click(panel, "key.4", "key.2", "memory.store", "key.8", "memory.add");
                click(panel, "memory.list");
            });
            capture(target, "elozmenyek", panel -> {
                click(panel, "key.2", "key.add", "key.3", "key.multiply", "key.4", "key.equals");
                click(panel, "key.1", "key.0", "key.0", "key.subtract", "key.1", "key.5", "key.percent",
                        "key.equals");
                click(panel, "key.1", "key.divide", "key.3", "key.equals");
                click(panel, "header.history");
            });
            capture(target, "kezelofelulet-reszei", panel ->
                    click(panel, "key.1", "key.2", "key.3", "key.4", "key.decimal", "key.5", "key.add",
                            "key.6", "key.7", "key.8"), ANNOTATED);
            capture(target, "menu", panel -> {
                click(panel, "key.7", "key.multiply", "key.6", "key.equals");
                click(panel, "header.menu");
            });
        });
        System.exit(0);
    }

    /**
     * The numbered callouts of the annotated overview: component name and where the badge goes,
     * as fractions of the component's width and height.
     */
    private static final List<Callout> ANNOTATED = List.of(
            new Callout("header.menu", 0.95, 0.95),
            new Callout("header.title", 0.5, 1.3),
            new Callout("header.keepOnTop", 0.95, 0.15),
            new Callout("header.history", 0.15, 0.15),
            new Callout("display.expression", 0.1, 0.5),
            new Callout("display.value", 0.1, 0.5),
            new Callout("memoryRow", 0.5, 0.95),
            new Callout("keypad", 0.5, 0.5));

    private static final Color BADGE = new Color(0xC42B1C);
    private static final int BADGE_SIZE = 20;

    private record Callout(String component, double x, double y) {
    }

    private static void capture(Path directory, String name, Scenario scenario) {
        capture(directory, name, scenario, List.of());
    }

    private interface Scenario {
        void play(CalculatorPanel panel);
    }

    private static void capture(Path directory, String name, Scenario scenario, List<Callout> callouts) {
        NumberFormatter formatter = NumberFormatter.forLocale(Locale.forLanguageTag("hu-HU"));
        CalculatorController controller = CalculatorController.create(formatter);
        JFrame frame = new JFrame("Calculator");
        CalculatorPanel panel = new CalculatorPanel(controller, formatter.decimalSeparator(), keepOnTop -> { });
        frame.setContentPane(panel);
        frame.pack();
        scenario.play(panel);
        panel.validate();
        layoutTree(panel);

        int width = panel.getWidth();
        int height = panel.getHeight();
        BufferedImage image = new BufferedImage(width * SCALE + 2, height * SCALE + 2, BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = image.createGraphics();
        graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        graphics.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        graphics.setColor(FRAME);
        graphics.fillRect(0, 0, image.getWidth(), image.getHeight());
        graphics.translate(1, 1);
        graphics.scale(SCALE, SCALE);
        panel.printAll(graphics);
        for (int i = 0; i < callouts.size(); i++) {
            drawBadge(graphics, panel, callouts.get(i), i + 1);
        }
        graphics.dispose();
        frame.dispose();

        try {
            ImageIO.write(image, "png", directory.resolve(name + ".png").toFile());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        System.out.println("Saved " + directory.resolve(name + ".png"));
    }

    private static void drawBadge(Graphics2D graphics, CalculatorPanel panel, Callout callout, int number) {
        Component component = findComponent(panel, callout.component());
        if (component == null) {
            throw new IllegalStateException("No component named " + callout.component());
        }
        Rectangle bounds = SwingUtilities.convertRectangle(component.getParent(), component.getBounds(), panel);
        int centerX = (int) Math.round(bounds.x + bounds.width * callout.x());
        int centerY = (int) Math.round(bounds.y + bounds.height * callout.y());
        int left = centerX - BADGE_SIZE / 2;
        int top = centerY - BADGE_SIZE / 2;
        graphics.setColor(Color.WHITE);
        graphics.fillOval(left - 2, top - 2, BADGE_SIZE + 4, BADGE_SIZE + 4);
        graphics.setColor(BADGE);
        graphics.fillOval(left, top, BADGE_SIZE, BADGE_SIZE);
        graphics.setColor(Color.WHITE);
        graphics.setFont(new Font("Segoe UI", Font.BOLD, 13));
        FontMetrics metrics = graphics.getFontMetrics();
        String text = Integer.toString(number);
        graphics.drawString(text, centerX - metrics.stringWidth(text) / 2,
                centerY + (metrics.getAscent() - metrics.getDescent()) / 2);
    }

    private static Component findComponent(Container container, String name) {
        for (Component child : container.getComponents()) {
            if (name.equals(child.getName())) {
                return child;
            }
            if (child instanceof Container nested) {
                Component found = findComponent(nested, name);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static void layoutTree(Component component) {
        component.doLayout();
        if (component instanceof Container container) {
            for (Component child : container.getComponents()) {
                layoutTree(child);
            }
        }
    }

    private static void click(CalculatorPanel panel, String... names) {
        for (String name : names) {
            AbstractButton button = find(panel, name);
            if (button == null) {
                throw new IllegalStateException("No button named " + name);
            }
            button.doClick(0);
        }
    }

    private static AbstractButton find(Container container, String name) {
        for (Component child : container.getComponents()) {
            if (child instanceof AbstractButton button && name.equals(button.getName())) {
                return button;
            }
            if (child instanceof Container nested) {
                AbstractButton found = find(nested, name);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }
}
