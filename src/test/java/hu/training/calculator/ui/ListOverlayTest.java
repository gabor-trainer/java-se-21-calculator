package hu.training.calculator.ui;

import hu.training.calculator.controller.HistoryItem;

import java.awt.Component;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import javax.swing.JLabel;
import javax.swing.SwingConstants;
import org.junit.jupiter.api.Test;

import static hu.training.calculator.ui.UiTestSupport.count;
import static hu.training.calculator.ui.UiTestSupport.exists;
import static hu.training.calculator.ui.UiTestSupport.find;
import static hu.training.calculator.ui.UiTestSupport.paint;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

class ListOverlayTest {

    private final List<Integer> selected = new ArrayList<>();
    private final AtomicInteger clears = new AtomicInteger();
    private final ListOverlay<String> overlay = new ListOverlay<>("list", "Nothing here", "Clear",
            ListEntries::memory, selected::add, clears::incrementAndGet);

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
        assertThat(clear.getToolTipText()).isEqualTo("Clear");
        assertThat(find(overlay, "list.item.0", KeyButton.class).getText()).isEqualTo("5");
        assertThat(find(overlay, "list.item.1", KeyButton.class).getText()).isEqualTo("1 234,5");
    }

    @Test
    void replacesTheItems() {
        overlay.setItems(List.of("5", "6"));

        overlay.setItems(List.of("7"));

        assertThat(find(overlay, "list.item.0", KeyButton.class).getText()).isEqualTo("7");
        assertThat(exists(overlay, "list.item.1")).isFalse();
    }

    @Test
    void clickingAnEntrySelectsItsIndex() {
        overlay.setItems(List.of("5", "6"));

        find(overlay, "list.item.1", KeyButton.class).doClick(0);

        assertThat(selected).containsExactly(1);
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
        assertThat(count(image, Theme.OVERLAY_BACKGROUND)).isPositive();
    }

    @Test
    void entryListScrollsVerticallyOnly() {
        ListOverlay.EntryList list = new ListOverlay.EntryList();
        list.add(new JLabel("x"));

        assertThat(list.getScrollableTracksViewportWidth()).isTrue();
        assertThat(list.getScrollableTracksViewportHeight()).isFalse();
        assertThat(list.getPreferredScrollableViewportSize()).isEqualTo(list.getPreferredSize());
        assertThat(list.getScrollableUnitIncrement(new Rectangle(0, 0, 10, 100), SwingConstants.VERTICAL, 1))
                .isPositive();
        assertThat(list.getScrollableBlockIncrement(new Rectangle(0, 0, 10, 100), SwingConstants.VERTICAL, 1))
                .isEqualTo(100);
    }

    @Test
    void historyEntriesShowTheExpressionAboveTheResult() {
        KeyButton entry = ListEntries.history(new HistoryItem("5 + 3 =", "8"));

        Component[] labels = entry.getComponents();
        assertThat(labels).hasSize(2);
        assertThat(((JLabel) labels[0]).getText()).isEqualTo("5 + 3 =");
        assertThat(((JLabel) labels[0]).getForeground()).isEqualTo(Theme.TEXT_SECONDARY);
        assertThat(((JLabel) labels[1]).getText()).isEqualTo("8");
        assertThat(((JLabel) labels[1]).getFont().getSize2D()).isEqualTo(Theme.LIST_VALUE_FONT_SIZE);
        assertThat(entry.getPreferredSize().height).isGreaterThan(40);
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
