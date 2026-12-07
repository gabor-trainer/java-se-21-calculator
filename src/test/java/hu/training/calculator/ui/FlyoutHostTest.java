package hu.training.calculator.ui;

import java.awt.Canvas;
import java.awt.Component;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import javax.swing.ActionMap;
import javax.swing.ComponentInputMap;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import org.junit.jupiter.api.Test;

import static hu.training.calculator.ui.UiTestSupport.find;
import static hu.training.calculator.ui.UiTestSupport.model;
import static hu.training.calculator.ui.UiTestSupport.pressMouse;
import static hu.training.calculator.ui.UiTestSupport.strike;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

@OnEdt
class FlyoutHostTest {

    private final JPanel root = new JPanel();
    private final ComponentInputMap baseKeys = new ComponentInputMap(root);
    private final ComponentInputMap flyoutKeys = new ComponentInputMap(root);
    private final AtomicInteger closings = new AtomicInteger();
    private final JPanel keypad = named(new JPanel(), "keypad");
    private final List<String> clicked = new ArrayList<>();
    private final List<KeyButton> historyItems = List.of(item("first"), item("second"));
    private final FlyoutSelection historySelection = new FlyoutSelection(() -> historyItems);
    private final KeyButton historyToggle = named(new KeyButton(ButtonStyle.FLAT), "historyToggle");
    private final JPanel historyCard = named(new JPanel(), "historyCard");
    private final JPanel memoryCard = named(new JPanel(), "memoryCard");
    private final JLabel outside = named(new JLabel("0"), "outside");
    private final FlyoutHost host;

    FlyoutHostTest() {
        flyoutKeys.setParent(baseKeys);
        root.setInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW, flyoutKeys);
        baseKeys.put(Shortcut.key(KeyEvent.VK_ENTER).keyStroke(), "equals");
        ActionMap actions = root.getActionMap();
        actions.put("equals", Actions.of(() -> clicked.add("equals")));
        host = new FlyoutHost(keypad, flyoutKeys, actions, closings::incrementAndGet);
        host.add(Overlay.HISTORY, historyCard, historySelection, historyToggle);
        host.add(Overlay.MEMORY, memoryCard, new FlyoutSelection(List::of), new KeyButton(ButtonStyle.FLAT));
        historyItems.forEach(historyCard::add);
        root.add(host.panel());
        root.add(outside);
        root.add(historyToggle);
        host.dismissOnPress(outside);
        host.dismissOnPress(historyToggle);
    }

    @Test
    void showsTheKeypadAtFirst() {
        assertThat(host.current()).isEqualTo(Overlay.NONE);
        assertThat(keypad.isVisible()).isTrue();
        assertThat(historyCard.isVisible()).isFalse();
        assertThat(host.panel().getName()).isEqualTo("lowerArea");
    }

    @Test
    void togglesAFlyout() {
        host.toggle(Overlay.HISTORY);
        assertThat(host.current()).isEqualTo(Overlay.HISTORY);
        assertThat(historyCard.isVisible()).isTrue();
        assertThat(keypad.isVisible()).isFalse();

        host.toggle(Overlay.HISTORY);
        assertThat(host.current()).isEqualTo(Overlay.NONE);
        assertThat(keypad.isVisible()).isTrue();
        assertThat(closings).as("focus handed back").hasValue(1);
    }

    @Test
    void openingAnotherFlyoutReplacesTheOpenOne() {
        host.open(Overlay.HISTORY);

        host.toggle(Overlay.MEMORY);

        assertThat(host.current()).isEqualTo(Overlay.MEMORY);
        assertThat(memoryCard.isVisible()).isTrue();
        assertThat(closings).hasValue(0);
    }

    @Test
    void navigationKeysWorkOnlyWhileAFlyoutIsOpen() {
        strike(root, KeyEvent.VK_ENTER);
        assertThat(clicked).containsExactly("equals");

        host.open(Overlay.HISTORY);
        strike(root, KeyEvent.VK_DOWN);
        strike(root, KeyEvent.VK_DOWN);
        strike(root, KeyEvent.VK_UP);
        strike(root, KeyEvent.VK_ENTER);
        assertThat(clicked).containsExactly("equals", "first");

        strike(root, KeyEvent.VK_ESCAPE);
        assertThat(host.current()).isEqualTo(Overlay.NONE);
        assertThat(flyoutKeys.size()).isZero();
        strike(root, KeyEvent.VK_ENTER);
        assertThat(clicked).containsExactly("equals", "first", "equals");
    }

    @Test
    void openingClearsTheSelection() {
        host.open(Overlay.HISTORY);
        strike(root, KeyEvent.VK_DOWN);
        host.close();

        host.open(Overlay.HISTORY);

        assertThat(historySelection.selected()).isNull();
    }

    @Test
    void closesWhenTheContentBecomesUnavailable() {
        host.open(Overlay.MEMORY);
        host.update(model(false, List.of("5")));
        assertThat(host.current()).isEqualTo(Overlay.MEMORY);

        host.update(model(false, List.of()));
        assertThat(host.current()).isEqualTo(Overlay.NONE);
    }

    @Test
    void aPressOutsideClosesTheFlyout() {
        host.open(Overlay.HISTORY);

        pressMouse(outside);

        assertThat(host.current()).isEqualTo(Overlay.NONE);
    }

    @Test
    void aPressOnTheOwnToggleLeavesTheClosingToTheToggle() {
        host.open(Overlay.HISTORY);

        pressMouse(historyToggle);

        assertThat(host.current()).isEqualTo(Overlay.HISTORY);
    }

    @Test
    void aPressOnAnotherFlyoutsToggleClosesTheOpenFlyout() {
        host.open(Overlay.MEMORY);

        pressMouse(historyToggle);

        assertThat(host.current()).isEqualTo(Overlay.NONE);
    }

    @Test
    void aPressWhileNothingIsOpenDoesNothing() {
        pressMouse(outside);

        assertThat(closings).hasValue(0);
    }

    @Test
    void lightDismissReachesNestedAndPlainAwtComponents() {
        JPanel area = new JPanel();
        JLabel nested = named(new JLabel("x"), "nested");
        Canvas canvas = new Canvas();
        area.add(nested);
        area.add(canvas);
        host.dismissOnPress(area);
        host.open(Overlay.HISTORY);

        pressMouse(find(area, "nested", JLabel.class));
        assertThat(host.current()).isEqualTo(Overlay.NONE);

        host.open(Overlay.HISTORY);
        pressMouse(canvas);
        assertThat(host.current()).isEqualTo(Overlay.NONE);
    }

    @Test
    void openingAnUnknownFlyoutFails() {
        assertThatNullPointerException().isThrownBy(() -> host.open(Overlay.MENU));
    }

    @Test
    void requiresItsParts() {
        ActionMap actions = new ActionMap();
        assertThatNullPointerException().isThrownBy(() -> new FlyoutHost(keypad, null, actions, () -> { }));
        assertThatNullPointerException().isThrownBy(() -> new FlyoutHost(keypad, flyoutKeys, actions, null));
        assertThatNullPointerException()
                .isThrownBy(() -> host.add(Overlay.MENU, new JPanel(), null, historyToggle));
    }

    private KeyButton item(String name) {
        KeyButton button = new KeyButton(ButtonStyle.FLAT);
        button.setName(name);
        button.addActionListener(event -> clicked.add(name));
        return button;
    }

    private static <T extends Component> T named(T component, String name) {
        component.setName(name);
        return component;
    }
}
