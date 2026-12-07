package hu.training.calculator.ui;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import javax.swing.JLabel;
import org.junit.jupiter.api.Test;

import static hu.training.calculator.ui.UiTestSupport.find;
import static hu.training.calculator.ui.UiTestSupport.model;
import static hu.training.calculator.ui.UiTestSupport.paint;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

class MenuOverlayTest {

    private final AtomicInteger undos = new AtomicInteger();
    private final AtomicInteger redos = new AtomicInteger();
    private final MenuOverlay menu = new MenuOverlay(undos::incrementAndGet, redos::incrementAndGet);

    @Test
    void itemsShowTheirShortcuts() {
        assertThat(find(menu, "menu.undo", KeyButton.class).getText()).isEqualTo("Undo");
        assertThat(find(menu, "menu.undo.shortcut", JLabel.class).getText()).isEqualTo("Ctrl+Z");
        assertThat(find(menu, "menu.redo.shortcut", JLabel.class).getText()).isEqualTo("Ctrl+Y");
    }

    @Test
    void itemsRunTheirActions() {
        find(menu, "menu.undo", KeyButton.class).doClick(0);
        find(menu, "menu.redo", KeyButton.class).doClick(0);

        assertThat(undos).hasValue(1);
        assertThat(redos).hasValue(1);
    }

    @Test
    void itemsFollowUndoAndRedoAvailability() {
        menu.update(model(List.of(), true, false));

        assertThat(find(menu, "menu.undo", KeyButton.class).isEnabled()).isTrue();
        assertThat(find(menu, "menu.undo.shortcut", JLabel.class).getForeground()).isEqualTo(Theme.TEXT_SECONDARY);
        assertThat(find(menu, "menu.redo", KeyButton.class).isEnabled()).isFalse();
        assertThat(find(menu, "menu.redo.shortcut", JLabel.class).getForeground()).isEqualTo(Theme.TEXT_DISABLED);
    }

    @Test
    void stacksTheItemsAtTheTop() {
        paint(menu, 312, 290);

        KeyButton redo = find(menu, "menu.redo", KeyButton.class);
        assertThat(redo.getY()).isEqualTo(Theme.MARGIN + redo.getHeight());
        assertThat(redo.getWidth()).isEqualTo(312 - 2 * Theme.MARGIN);
    }

    @Test
    void itemsRequireAnAction() {
        assertThatNullPointerException().isThrownBy(() -> new MenuOverlay.Item("n", "t", "s", null));
    }
}
