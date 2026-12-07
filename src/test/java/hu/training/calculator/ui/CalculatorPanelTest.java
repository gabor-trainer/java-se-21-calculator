package hu.training.calculator.ui;

import hu.training.calculator.command.DigitCommand;
import hu.training.calculator.controller.CalculatorController;
import hu.training.calculator.core.NumberFormatter;

import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import javax.swing.InputMap;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static hu.training.calculator.ui.UiTestSupport.count;
import static hu.training.calculator.ui.UiTestSupport.ctrl;
import static hu.training.calculator.ui.UiTestSupport.find;
import static hu.training.calculator.ui.UiTestSupport.formatter;
import static hu.training.calculator.ui.UiTestSupport.paint;
import static hu.training.calculator.ui.UiTestSupport.pressMouse;
import static hu.training.calculator.ui.UiTestSupport.strike;
import static hu.training.calculator.ui.UiTestSupport.type;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

@OnEdt
class CalculatorPanelTest {

    private final CalculatorController controller = CalculatorController.create(formatter());
    private final List<Boolean> keepOnTop = new ArrayList<>();
    private final CalculatorPanel panel = new CalculatorPanel(controller, ',', true, keepOnTop::add);

    CalculatorPanelTest() {
        panel.addNotify();
    }

    @AfterEach
    void detach() {
        panel.removeNotify();
    }

    @Test
    void showsTheInitialState() {
        assertThat(display()).isEqualTo("0");
        assertThat(key("key.decimal").getText()).isEqualTo(",");
        assertThat(key("memory.clear").isEnabled()).isFalse();
        assertThat(key("memory.recall").isEnabled()).isFalse();
        assertThat(key("memory.list").isEnabled()).isFalse();
        assertThat(key("memory.store").isEnabled()).isTrue();
        assertThat(panel.overlay()).isEqualTo(Overlay.NONE);
        assertThat(panel.getPreferredSize().width).isEqualTo(Theme.CONTENT_WIDTH);
        assertThat(panel.getPreferredSize().height).isEqualTo(Theme.CONTENT_HEIGHT);
        assertThat(panel.isFocusable()).isTrue();
        assertThat(CalculatorPanel.TITLE).isEqualTo("Calculator");
    }

    @Test
    void rendersTheControllerStateWhenCreated() {
        CalculatorController busy = CalculatorController.create(formatter());
        busy.execute(new DigitCommand(9));

        CalculatorPanel fresh = new CalculatorPanel(busy, ',', true, value -> { });

        assertThat(find(fresh, "display.value", JLabel.class).getText()).isEqualTo("9");
    }

    @Test
    void followsTheControllerOnlyWhileDisplayable() {
        controller.execute(new DigitCommand(9));
        assertThat(display()).isEqualTo("9");

        panel.removeNotify();
        controller.execute(new DigitCommand(8));
        assertThat(display()).as("no longer observing").isEqualTo("9");

        panel.addNotify();
        assertThat(display()).as("catches up when shown again").isEqualTo("98");
    }

    @Test
    void createBuildsTheControllerAndTheViewFromOneFormatter() {
        CalculatorPanel created = CalculatorPanel.create(new NumberFormatter('.', ','), true, value -> { });
        created.addNotify();
        try {
            assertThat(find(created, "key.decimal", KeyButton.class).getText()).isEqualTo(".");
            type(created, "1.5");
            assertThat(find(created, "display.value", JLabel.class).getText()).isEqualTo("1.5");
        } finally {
            created.removeNotify();
        }
    }

    @Test
    void clickingKeysCalculates() {
        click("key.1", "key.2", "key.add", "key.3", "key.equals");

        assertThat(display()).isEqualTo("15");
        assertThat(find(panel, "display.expression", JLabel.class).getText()).isNotEmpty();
    }

    @Test
    void typingOnTheMainKeyboardCalculates() {
        type(panel, "12+3=");
        assertThat(display()).isEqualTo("15");

        type(panel, "6*7");
        strike(panel, KeyEvent.VK_ENTER);
        assertThat(display()).isEqualTo("42");

        type(panel, "9-4/5=");
        assertThat(display()).isEqualTo("1");
    }

    @Test
    void numericKeypadDigitsAndOperatorsWork() {
        numpad(KeyEvent.VK_NUMPAD9, '9');
        numpad(KeyEvent.VK_DIVIDE, '/');
        numpad(KeyEvent.VK_NUMPAD3, '3');
        numpad(KeyEvent.VK_MULTIPLY, '*');
        numpad(KeyEvent.VK_NUMPAD4, '4');
        numpad(KeyEvent.VK_SUBTRACT, '-');
        numpad(KeyEvent.VK_NUMPAD1, '1');
        numpad(KeyEvent.VK_ADD, '+');
        numpad(KeyEvent.VK_NUMPAD0, '0');
        numpad(KeyEvent.VK_DECIMAL, ',');
        numpad(KeyEvent.VK_NUMPAD5, '5');
        strike(panel, KeyEvent.VK_ENTER);

        assertThat(display()).isEqualTo("11,5");
    }

    @Test
    void shiftFiveTypesPercent() {
        type(panel, "50+10");

        strike(panel, KeyEvent.VK_5, KeyEvent.SHIFT_DOWN_MASK, '%');

        assertThat(display()).isEqualTo("5");
    }

    @Test
    void ctrlRRecallsMemoryWithoutTakingTheReciprocal() {
        type(panel, "5");
        ctrl(panel, KeyEvent.VK_M);
        type(panel, "4");

        ctrl(panel, KeyEvent.VK_R);

        assertThat(display()).isEqualTo("5");
        assertThat(controller.model().expression()).doesNotContain("1/");
    }

    @Test
    void typingEditsTheEntry() {
        type(panel, "12.5");
        assertThat(display()).isEqualTo("12,5");

        strike(panel, KeyEvent.VK_BACK_SPACE);
        type(panel, ",");
        assertThat(display()).isEqualTo("12,");

        strike(panel, KeyEvent.VK_F9);
        assertThat(display()).startsWith("-12");

        strike(panel, KeyEvent.VK_DELETE);
        assertThat(display()).isEqualTo("0");
    }

    @Test
    void typingAppliesUnaryOperations() {
        type(panel, "3q");
        assertThat(display()).isEqualTo("9");

        type(panel, "@");
        assertThat(display()).isEqualTo("3");

        type(panel, "4R");
        assertThat(display()).isEqualTo("0,25");
    }

    @Test
    void aShortcutShowsItsKeyPressed() {
        type(panel, "7");

        assertThat(key("key.7").state()).isEqualTo(ButtonState.PRESSED);
        assertThat(key("key.8").state()).isEqualTo(ButtonState.NORMAL);
    }

    @Test
    void everyDeclaredShortcutIsBound() {
        InputMap inputMap = panel.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        List<KeySpec> specs = new ArrayList<>(KeySpecs.keypad(','));
        specs.addAll(KeySpecs.memory());

        for (KeySpec spec : specs) {
            spec.shortcuts().forEach(shortcut -> assertThat(inputMap.get(shortcut.keyStroke()))
                    .as(shortcut.text()).isEqualTo(spec.name()));
        }
        for (PanelShortcut shortcut : PanelShortcut.values()) {
            assertThat(inputMap.get(shortcut.shortcut().keyStroke())).isEqualTo(shortcut.name());
        }
    }

    @Test
    void iconKeysHaveAccessibleNames() {
        assertThat(key("key.backspace").getAccessibleContext().getAccessibleName()).isEqualTo("Backspace");
        assertThat(key("key.equals").getAccessibleContext().getAccessibleName()).isEqualTo("Equals");
        assertThat(key("memory.list").getAccessibleContext().getAccessibleName()).isEqualTo("Memory list");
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

        strike(panel, KeyEvent.VK_ESCAPE);

        assertThat(display()).isEqualTo("0");
        assertThat(controller.model().expression()).isEmpty();
    }

    @Test
    void memoryKeysStoreAndRecall() {
        type(panel, "5");
        ctrl(panel, KeyEvent.VK_M);
        assertThat(key("memory.clear").isEnabled()).isTrue();
        assertThat(key("memory.list").isEnabled()).isTrue();

        ctrl(panel, KeyEvent.VK_P);
        type(panel, "8");
        ctrl(panel, KeyEvent.VK_R);
        assertThat(display()).isEqualTo("10");

        ctrl(panel, KeyEvent.VK_Q);
        ctrl(panel, KeyEvent.VK_R);
        assertThat(display()).isEqualTo("0");

        ctrl(panel, KeyEvent.VK_L);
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
        ctrl(panel, KeyEvent.VK_P);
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
        assertThat(find(latest, "entry.result", JLabel.class).getText()).isEqualTo("20");

        click("overlay.history.item.1");
        assertThat(display()).isEqualTo("5");
        assertThat(panel.overlay()).isEqualTo(Overlay.NONE);
    }

    @Test
    void flyoutsAreUsableFromTheKeyboard() {
        type(panel, "2+3=");
        type(panel, "4*5=");
        ctrl(panel, KeyEvent.VK_H);

        strike(panel, KeyEvent.VK_DOWN);
        strike(panel, KeyEvent.VK_DOWN);
        assertThat(key("overlay.history.item.1").state()).isEqualTo(ButtonState.HOVER);
        strike(panel, KeyEvent.VK_ENTER);

        assertThat(display()).isEqualTo("5");
        assertThat(panel.overlay()).isEqualTo(Overlay.NONE);
        assertThat(controller.model().history()).as("Enter picked, did not evaluate").hasSize(2);
    }

    @Test
    void historyFlyoutTogglesFromTheKeyboardAndEscapeOnlyClosesIt() {
        ctrl(panel, KeyEvent.VK_H);
        assertThat(panel.overlay()).isEqualTo(Overlay.HISTORY);
        assertThat(find(panel, "overlay.history.empty", JLabel.class).getText()).isEqualTo("There's no history yet");

        ctrl(panel, KeyEvent.VK_H);
        assertThat(panel.overlay()).isEqualTo(Overlay.NONE);

        click("header.history");
        type(panel, "5");
        strike(panel, KeyEvent.VK_ESCAPE);
        assertThat(panel.overlay()).isEqualTo(Overlay.NONE);
        assertThat(display()).as("escape only closed the flyout").isEqualTo("5");
    }

    @Test
    void aPressOutsideTheFlyoutClosesIt() {
        click("header.history");

        pressMouse(find(panel, "display.value", JLabel.class));
        assertThat(panel.overlay()).isEqualTo(Overlay.NONE);

        click("header.menu");
        pressMouse(key("memory.store"));
        assertThat(panel.overlay()).isEqualTo(Overlay.NONE);
    }

    @Test
    void aPressOnTheFlyoutsOwnToggleDoesNotDismissIt() {
        click("header.history");

        pressMouse(key("header.history"));

        assertThat(panel.overlay()).isEqualTo(Overlay.HISTORY);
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

        ctrl(panel, KeyEvent.VK_Z);
        assertThat(display()).isEqualTo("3");

        ctrl(panel, KeyEvent.VK_Y);
        assertThat(display()).isEqualTo("34");
    }

    @Test
    void keepOnTopIsAppliedByTheHandler() {
        click("header.keepOnTop");

        assertThat(keepOnTop).containsExactly(true);
        assertThat(panel.isKeptOnTop()).isTrue();
    }

    @Test
    void keepOnTopIsHiddenWhenUnsupported() {
        CalculatorPanel unsupported = CalculatorPanel.create(formatter(), false, value -> { });

        assertThat(find(unsupported, "header.keepOnTop", KeyButton.class).isVisible()).isFalse();
    }

    @Test
    void laysOutTheKeypadBelowTheMemoryRowLikeWindows() {
        int keypadTop = Theme.HEADER_HEIGHT + Theme.DISPLAY_HEIGHT + Theme.MEMORY_ROW_HEIGHT + Theme.KEY_GAP;
        int keyHeight = 47;
        int rows = 6;
        int height = keypadTop + rows * keyHeight + (rows - 1) * Theme.KEY_GAP + Theme.MARGIN;
        type(panel, "1234,5+");

        BufferedImage image = paint(panel, Theme.CONTENT_WIDTH, height);

        KeyButton percent = key("key.percent");
        assertThat(SwingUtilities.convertPoint(percent, 0, 0, panel).y).isEqualTo(keypadTop);
        assertThat(percent.getHeight()).isEqualTo(keyHeight);
        assertThat(count(image, Theme.BACKGROUND)).isPositive();
        assertThat(count(image, Theme.DIGIT_KEY)).as("digit keys").isPositive();
        assertThat(count(image, Theme.ACCENT)).as("equals key").isPositive();
    }

    @Test
    void requiresAController() {
        assertThatNullPointerException().isThrownBy(() -> new CalculatorPanel(null, ',', true, value -> { }));
    }

    private void numpad(int keyCode, char character) {
        strike(panel, keyCode, 0, character);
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
}
