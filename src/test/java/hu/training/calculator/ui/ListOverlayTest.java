package hu.training.calculator.ui;

import hu.training.calculator.controller.HistoryItem;

import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import org.junit.jupiter.api.Test;

import static hu.training.calculator.ui.UiTestSupport.count;
import static hu.training.calculator.ui.UiTestSupport.exists;
import static hu.training.calculator.ui.UiTestSupport.find;
import static hu.training.calculator.ui.UiTestSupport.paint;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

@OnEdt
class ListOverlayTest {

    private final List<Integer> selected = new ArrayList<>();
    private final AtomicInteger clears = new AtomicInteger();
    private final AtomicInteger builds = new AtomicInteger();
    private final ListOverlay<String> overlay = new ListOverlay<>("list", "Nothing here", "Clear list",
            value -> {
                builds.incrementAndGet();
                return ListEntries.memory(value);
            },
            selected::add, clears::incrementAndGet);

    @Test
    void showsTheEmptyTextWithoutABin() {
        JLabel empty = find(overlay, "list.empty", JLabel.class);

        assertThat(empty.getText()).isEqualTo("Nothing here");
        assertThat(empty.isVisible()).isTrue();
        assertThat(find(overlay, "list.clear", KeyButton.class).isVisible()).isFalse();
        assertThat(overlay.getName()).isEqualTo("list");
    }

    @Test
    void listsTheItems() {
        overlay.setItems(List.of("5", "1 234,5"));

        assertThat(find(overlay, "list.empty", JLabel.class).isVisible()).isFalse();
        KeyButton clear = find(overlay, "list.clear", KeyButton.class);
        assertThat(clear.isVisible()).isTrue();
        assertThat(clear.getToolTipText()).isEqualTo("Clear list");
        assertThat(clear.getAccessibleContext().getAccessibleName()).isEqualTo("Clear list");
        assertThat(find(overlay, "list.item.0", KeyButton.class).getText()).isEqualTo("5");
        assertThat(find(overlay, "list.item.1", KeyButton.class).getText()).isEqualTo("1 234,5");
    }

    @Test
    void replacesChangedItems() {
        overlay.setItems(List.of("5", "6"));

        overlay.setItems(List.of("7"));

        assertThat(find(overlay, "list.item.0", KeyButton.class).getText()).isEqualTo("7");
        assertThat(exists(overlay, "list.item.1")).isFalse();
    }

    @Test
    void keepsTheEntriesWhenTheItemsAreUnchanged() {
        overlay.setItems(List.of("5", "6"));
        KeyButton first = find(overlay, "list.item.0", KeyButton.class);

        overlay.setItems(new ArrayList<>(List.of("5", "6")));

        assertThat(builds).hasValue(2);
        assertThat(find(overlay, "list.item.0", KeyButton.class)).isSameAs(first);
    }

    @Test
    void clickingAnEntrySelectsItsIndex() {
        overlay.setItems(List.of("5", "6"));

        find(overlay, "list.item.1", KeyButton.class).doClick(0);

        assertThat(selected).containsExactly(1);
    }

    @Test
    void keyboardSelectionPicksAnEntry() {
        overlay.setItems(List.of("5", "6"));

        overlay.selection().move(1);
        overlay.selection().move(1);
        overlay.selection().pick();

        assertThat(selected).containsExactly(1);
    }

    @Test
    void newItemsClearTheKeyboardSelection() {
        overlay.setItems(List.of("5"));
        overlay.selection().move(1);
        KeyButton old = find(overlay, "list.item.0", KeyButton.class);

        overlay.setItems(List.of("6"));

        assertThat(overlay.selection().selected()).isNull();
        assertThat(old.state()).isEqualTo(ButtonState.NORMAL);
    }

    @Test
    void theBinClearsTheList() {
        overlay.setItems(List.of("5"));

        find(overlay, "list.clear", KeyButton.class).doClick(0);

        assertThat(clears).hasValue(1);
    }

    @Test
    void entriesStretchToTheFullWidth() {
        overlay.setItems(List.of("5"));

        BufferedImage image = paint(overlay, 312, 290);

        KeyButton entry = find(overlay, "list.item.0", KeyButton.class);
        assertThat(entry.getWidth()).isGreaterThan(250);
        assertThat(count(image, Theme.FLYOUT_BACKGROUND)).isPositive();
    }

    @Test
    void scrollingNeverTakesTheFocus() {
        JScrollPane scroll = find(overlay, "list.scroll", JScrollPane.class);

        assertThat(scroll.isFocusable()).isFalse();
        assertThat(scroll.getVerticalScrollBar().isFocusable()).isFalse();
    }

    @Test
    void entryListScrollsVerticallyOnly() {
        ListOverlay.EntryList list = new ListOverlay.EntryList();
        list.add(new JLabel("x"));

        assertThat(list.getScrollableTracksViewportWidth()).isTrue();
        assertThat(list.getScrollableTracksViewportHeight()).isFalse();
        assertThat(list.getPreferredScrollableViewportSize()).isEqualTo(list.getPreferredSize());
        assertThat(list.getScrollableUnitIncrement(new Rectangle(0, 0, 10, 100), SwingConstants.VERTICAL, 1))
                .isEqualTo(Theme.SCROLL_UNIT_INCREMENT);
        assertThat(list.getScrollableBlockIncrement(new Rectangle(0, 0, 10, 100), SwingConstants.VERTICAL, 1))
                .isEqualTo(100);
    }

    @Test
    void historyEntriesShowTheExpressionAboveTheResult() {
        KeyButton entry = ListEntries.history(new HistoryItem("5 + 3 =", "8"));

        JLabel expression = find(entry, "entry.expression", JLabel.class);
        JLabel result = find(entry, "entry.result", JLabel.class);
        assertThat(expression.getText()).isEqualTo("5 + 3 =");
        assertThat(expression.getForeground()).isEqualTo(Theme.TEXT_SECONDARY);
        assertThat(result.getText()).isEqualTo("8");
        assertThat(result.getFont().getSize2D()).isEqualTo(Theme.LIST_VALUE_FONT_SIZE);
        assertThat(entry.getAccessibleContext().getAccessibleName()).isEqualTo("5 + 3 = 8");
        paint(entry, 300, entry.getPreferredSize().height);
        assertThat(expression.getY()).isLessThan(result.getY());
    }

    @Test
    void historyEntryLabelsShowThePress() {
        KeyButton entry = ListEntries.history(new HistoryItem("5 + 3 =", "8"));

        entry.getModel().setArmed(true);
        entry.getModel().setPressed(true);

        assertThat(find(entry, "entry.expression", JLabel.class).getForeground()).isEqualTo(Theme.TEXT_PRESSED);
        assertThat(find(entry, "entry.result", JLabel.class).getForeground()).isEqualTo(Theme.TEXT_PRESSED);
    }

    @Test
    void requiresItsParts() {
        assertThatNullPointerException().isThrownBy(() -> new ListOverlay<String>(null, "", "",
                ListEntries::memory, index -> { }, () -> { }));
        assertThatNullPointerException().isThrownBy(() -> new ListOverlay<String>("n", "", "",
                null, index -> { }, () -> { }));
        assertThatNullPointerException().isThrownBy(() -> new ListOverlay<String>("n", "", "",
                ListEntries::memory, null, () -> { }));
        assertThatNullPointerException().isThrownBy(() -> new ListOverlay<String>("n", "", "",
                ListEntries::memory, index -> { }, null));
    }
}
