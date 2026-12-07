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

@OnEdt
class MenuOverlayTest {

    private final AtomicInteger undos = new AtomicInteger();
    private final AtomicInteger redos = new AtomicInteger();
    private final MenuOverlay menu = new MenuOverlay(undos::incrementAndGet, redos::incrementAndGet);

    @Test
    void itemsShowTheirShortcutsFromThePanelShortcutTable() {
        assertThat(find(menu, "menu.undo", KeyButton.class).getText())
                .isEqualTo(PanelShortcut.UNDO.description());
        assertThat(find(menu, "menu.undo.shortcut", JLabel.class).getText())
                .isEqualTo(PanelShortcut.UNDO.shortcut().text());
        assertThat(find(menu, "menu.redo.shortcut", JLabel.class).getText())
                .isEqualTo(PanelShortcut.REDO.shortcut().text());
        assertThat(find(menu, "menu.redo", KeyButton.class).getToolTipText())
                .isEqualTo(PanelShortcut.REDO.toolTip());
    }

    @Test
    void itemsRunTheirActions() {
        find(menu, "menu.undo", KeyButton.class).doClick(0);
        find(menu, "menu.redo", KeyButton.class).doClick(0);

        assertThat(undos).hasValue(1);
        assertThat(redos).hasValue(1);
    }

    @Test
    void itemsAndTheirShortcutsFollowUndoAndRedoAvailability() {
        menu.update(model(List.of(), true, false));

        assertThat(find(menu, "menu.undo", KeyButton.class).isEnabled()).isTrue();
        assertThat(find(menu, "menu.undo.shortcut", JLabel.class).getForeground()).isEqualTo(Theme.TEXT_SECONDARY);
        assertThat(find(menu, "menu.redo", KeyButton.class).isEnabled()).isFalse();
        assertThat(find(menu, "menu.redo.shortcut", JLabel.class).getForeground()).isEqualTo(Theme.TEXT_DISABLED);
    }

    @Test
    void keyboardSelectionSkipsUnavailableItems() {
        menu.update(model(List.of(), false, true));

        menu.selection().move(1);
        menu.selection().pick();

        assertThat(redos).hasValue(1);
        assertThat(undos).hasValue(0);
    }

    @Test
    void stacksTheItemsAtTheTop() {
        paint(menu, 312, 290);

        KeyButton redo = find(menu, "menu.redo", KeyButton.class);
        assertThat(redo.getY()).isEqualTo(Theme.MARGIN + Theme.MENU_ITEM_HEIGHT);
        assertThat(redo.getHeight()).isEqualTo(Theme.MENU_ITEM_HEIGHT);
        assertThat(redo.getWidth()).isEqualTo(312 - 2 * Theme.MARGIN);
    }

    @Test
    void requiresItsActions() {
        assertThatNullPointerException().isThrownBy(() -> new MenuOverlay(null, () -> { }));
        assertThatNullPointerException().isThrownBy(() -> new MenuOverlay(() -> { }, null));
    }
}
