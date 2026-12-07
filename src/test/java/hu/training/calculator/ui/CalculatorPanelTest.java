package hu.training.calculator.ui;

import hu.training.calculator.controller.CalculatorController;

import java.awt.Color;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import javax.swing.InputMap;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Test;

import static hu.training.calculator.ui.UiTestSupport.controller;
import static hu.training.calculator.ui.UiTestSupport.count;
import static hu.training.calculator.ui.UiTestSupport.find;
import static hu.training.calculator.ui.UiTestSupport.paint;
import static hu.training.calculator.ui.UiTestSupport.press;
import static hu.training.calculator.ui.UiTestSupport.type;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

class CalculatorPanelTest {

    private final CalculatorController controller = controller();
    private final List<Boolean> keepOnTop = new ArrayList<>();
    private final CalculatorPanel panel = new CalculatorPanel(controller, ',', keepOnTop::add);

    @Test
    void showsTheInitialState() {
        assertThat(display()).isEqualTo("0");
        assertThat(key("key.decimal").getText()).isEqualTo(",");
        assertThat(key("memory.clear").isEnabled()).isFalse();
        assertThat(key("memory.recall").isEnabled()).isFalse();
        assertThat(key("memory.list").isEnabled()).isFalse();
        assertThat(key("memory.store").isEnabled()).isTrue();
        assertThat(panel.overlay()).isEqualTo(Overlay.NONE);
        assertThat(panel.getPreferredSize()).isEqualTo(CalculatorPanel.PREFERRED_SIZE);
        assertThat(panel.isFocusable()).isTrue();
    }

    @Test
    void clickingKeysCalculates() {
        click("key.1", "key.2", "key.add", "key.3", "key.equals");

        assertThat(display()).isEqualTo("15");
        assertThat(find(panel, "display.expression", JLabel.class).getText()).isNotEmpty();
    }

    @Test
    void followsChangesMadeElsewhere() {
        controller.execute(new hu.training.calculator.command.DigitCommand(9));

        assertThat(display()).isEqualTo("9");
    }

    @Test
    void typingCalculates() {
        type(panel, "12+3=");
        assertThat(display()).isEqualTo("15");

        type(panel, "6*7");
        press(panel, KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0));
        assertThat(display()).isEqualTo("42");

        type(panel, "9-4/5=");
        assertThat(display()).isEqualTo("1");
    }

    @Test
    void typingEditsTheEntry() {
        type(panel, "12.5");
        assertThat(display()).isEqualTo("12,5");

        press(panel, KeyStroke.getKeyStroke(KeyEvent.VK_BACK_SPACE, 0));
        type(panel, ",");
        assertThat(display()).isEqualTo("12,");

        press(panel, KeyStroke.getKeyStroke(KeyEvent.VK_F9, 0));
        assertThat(display()).startsWith("-12");

        press(panel, KeyStroke.getKeyStroke(KeyEvent.VK_DELETE, 0));
        assertThat(display()).isEqualTo("0");
    }

    @Test
    void typingAppliesUnaryOperations() {
        type(panel, "3q");
        assertThat(display()).isEqualTo("9");

        type(panel, "@");
        assertThat(display()).isEqualTo("3");

        type(panel, "4r");
        assertThat(display()).isEqualTo("0,25");

        type(panel, "50+10%");
        assertThat(display()).isEqualTo("5");
    }

    @Test
    void everyDeclaredShortcutIsBound() {
        InputMap inputMap = panel.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        List<KeySpec> specs = new ArrayList<>(KeySpecs.keypad(','));
        specs.addAll(KeySpecs.memory());

        for (KeySpec spec : specs) {
            spec.keyStrokes().forEach(stroke -> assertThat(inputMap.get(stroke)).isEqualTo(spec.name()));
        }
    }

    @Test
    void anErrorDisablesTheOperations() {
        type(panel, "1/0=");

        assertThat(controller.model().error()).isTrue();
        for (String name : List.of("key.percent", "key.reciprocal", "key.square", "key.squareRoot", "key.divide",
                "key.multiply", "key.subtract", "key.add", "key.negate", "key.decimal", "memory.add",
                "memory.subtract", "memory.store")) {
            assertThat(key(name).isEnabled()).as(name).isFalse();
        }
        for (String name : List.of("key.0", "key.9", "key.clearEntry", "key.clear", "key.backspace",
                "key.equals")) {
            assertThat(key(name).isEnabled()).as(name).isTrue();
        }

        String error = display();
        type(panel, "+");
        assertThat(display()).isEqualTo(error);

        type(panel, "7");
        assertThat(display()).isEqualTo("7");
        assertThat(key("key.add").isEnabled()).isTrue();
    }

    @Test
    void escapeClearsWhenNoFlyoutIsOpen() {
        type(panel, "5+5");

        press(panel, KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0));

        assertThat(display()).isEqualTo("0");
        assertThat(controller.model().expression()).isEmpty();
    }

    @Test
    void memoryKeysStoreAndRecall() {
        type(panel, "5");
        press(panel, ctrl(KeyEvent.VK_M));
        assertThat(key("memory.clear").isEnabled()).isTrue();
        assertThat(key("memory.list").isEnabled()).isTrue();

        press(panel, ctrl(KeyEvent.VK_P));
        type(panel, "8");
        press(panel, ctrl(KeyEvent.VK_R));
        assertThat(display()).isEqualTo("10");

        press(panel, ctrl(KeyEvent.VK_Q));
        press(panel, ctrl(KeyEvent.VK_R));
        assertThat(display()).isEqualTo("0");

        press(panel, ctrl(KeyEvent.VK_L));
        assertThat(key("memory.recall").isEnabled()).isFalse();
    }

    @Test
    void memoryFlyoutListsAndRecallsValues() {
        type(panel, "5");
        click("memory.store");
        type(panel, "7");
        click("memory.store");
        type(panel, "9");

        click("memory.list");
        assertThat(panel.overlay()).isEqualTo(Overlay.MEMORY);
        assertThat(find(panel, "overlay.memory", ListOverlay.class).isVisible()).isTrue();
        assertThat(find(panel, "keypad", JComponent.class).isVisible()).isFalse();

        click("overlay.memory.item.1");
        assertThat(display()).isEqualTo("5");
        assertThat(panel.overlay()).isEqualTo(Overlay.NONE);
        assertThat(find(panel, "keypad", JComponent.class).isVisible()).isTrue();
    }

    @Test
    void memoryFlyoutTogglesAndStaysOpenWhileMemoryIsKept() {
        type(panel, "5");
        click("memory.store");

        click("memory.list");
        click("memory.add");
        assertThat(panel.overlay()).isEqualTo(Overlay.MEMORY);

        click("memory.list");
        assertThat(panel.overlay()).isEqualTo(Overlay.NONE);
    }

    @Test
    void clearingTheMemoryClosesItsFlyout() {
        type(panel, "5");
        click("memory.store");
        click("memory.list");

        click("overlay.memory.clear");

        assertThat(controller.model().memoryAvailable()).isFalse();
        assertThat(panel.overlay()).isEqualTo(Overlay.NONE);
    }

    @Test
    void historyFlyoutListsAndRecallsCalculations() {
        type(panel, "2+3=");
        type(panel, "4*5=");

        click("header.history");
        assertThat(panel.overlay()).isEqualTo(Overlay.HISTORY);
        KeyButton latest = key("overlay.history.item.0");
        assertThat(((JLabel) latest.getComponent(1)).getText()).isEqualTo("20");

        click("overlay.history.item.1");
        assertThat(display()).isEqualTo("5");
        assertThat(panel.overlay()).isEqualTo(Overlay.NONE);
    }

    @Test
    void historyFlyoutTogglesFromTheKeyboardAndCloses() {
        press(panel, ctrl(KeyEvent.VK_H));
        assertThat(panel.overlay()).isEqualTo(Overlay.HISTORY);
        assertThat(find(panel, "overlay.history.empty", JLabel.class).getText()).isEqualTo("There's no history yet");

        press(panel, ctrl(KeyEvent.VK_H));
        assertThat(panel.overlay()).isEqualTo(Overlay.NONE);

        click("header.history");
        type(panel, "5");
        press(panel, KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0));
        assertThat(panel.overlay()).isEqualTo(Overlay.NONE);
        assertThat(display()).as("escape only closed the flyout").isEqualTo("5");
    }

    @Test
    void historyBinClearsTheHistory() {
        type(panel, "2+3=");
        click("header.history");

        click("overlay.history.clear");

        assertThat(controller.model().history()).isEmpty();
        assertThat(panel.overlay()).isEqualTo(Overlay.HISTORY);
        assertThat(find(panel, "overlay.history.empty", JLabel.class).isVisible()).isTrue();
    }

    @Test
    void menuOffersUndoAndRedo() {
        type(panel, "12");
        click("header.menu");
        assertThat(panel.overlay()).isEqualTo(Overlay.MENU);
        assertThat(key("menu.undo").isEnabled()).isTrue();
        assertThat(key("menu.redo").isEnabled()).isFalse();

        click("menu.undo");
        assertThat(display()).isEqualTo("1");
        assertThat(panel.overlay()).isEqualTo(Overlay.NONE);

        click("header.menu");
        click("menu.redo");
        assertThat(display()).isEqualTo("12");

        click("header.menu");
        click("header.menu");
        assertThat(panel.overlay()).isEqualTo(Overlay.NONE);
    }

    @Test
    void ctrlZAndCtrlYUndoAndRedo() {
        type(panel, "34");

        press(panel, ctrl(KeyEvent.VK_Z));
        assertThat(display()).isEqualTo("3");

        press(panel, ctrl(KeyEvent.VK_Y));
        assertThat(display()).isEqualTo("34");
    }

    @Test
    void keepOnTopIsAppliedByTheHandler() {
        click("header.keepOnTop");

        assertThat(keepOnTop).containsExactly(true);
        assertThat(panel.isKeptOnTop()).isTrue();
    }

    @Test
    void paintsTheWholeWindow() {
        type(panel, "1234,5+");

        BufferedImage image = paint(panel, CalculatorPanel.PREFERRED_SIZE.width,
                CalculatorPanel.PREFERRED_SIZE.height);

        assertThat(count(image, Theme.BACKGROUND)).isPositive();
        assertThat(count(image, Color.WHITE)).as("digit keys").isPositive();
        assertThat(count(image, ButtonStyle.ACCENT.background().normal())).as("equals key").isPositive();
        int keypadTop = SwingUtilities.convertPoint(key("key.percent"), 0, 0, panel).y;
        assertThat(keypadTop).as("keypad below the memory row, as in Windows").isBetween(171, 173);
    }

    @Test
    void requiresAController() {
        assertThatNullPointerException().isThrownBy(() -> new CalculatorPanel(null, ',', value -> { }));
    }

    private String display() {
        return find(panel, "display.value", JLabel.class).getText();
    }

    private KeyButton key(String name) {
        return find(panel, name, KeyButton.class);
    }

    private void click(String... names) {
        for (String name : names) {
            key(name).doClick(0);
        }
    }

    private static KeyStroke ctrl(int keyCode) {
        return KeyStroke.getKeyStroke(keyCode, InputEvent.CTRL_DOWN_MASK);
    }
}
