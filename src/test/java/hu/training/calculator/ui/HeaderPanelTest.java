package hu.training.calculator.ui;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import javax.swing.JLabel;
import org.junit.jupiter.api.Test;

import static hu.training.calculator.ui.UiTestSupport.find;
import static hu.training.calculator.ui.UiTestSupport.paint;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

class HeaderPanelTest {

    private final AtomicInteger menuClicks = new AtomicInteger();
    private final AtomicInteger historyClicks = new AtomicInteger();
    private final List<Boolean> keepOnTop = new ArrayList<>();
    private final HeaderPanel header = new HeaderPanel(menuClicks::incrementAndGet, historyClicks::incrementAndGet,
            keepOnTop::add);

    @Test
    void showsTheModeTitle() {
        JLabel title = find(header, "header.title", JLabel.class);

        assertThat(title.getText()).isEqualTo("Standard");
        assertThat(title.getFont().getSize2D()).isEqualTo(Theme.TITLE_FONT_SIZE);
    }

    @Test
    void forwardsMenuAndHistoryClicks() {
        find(header, "header.menu", KeyButton.class).doClick(0);
        find(header, "header.history", KeyButton.class).doClick(0);
        find(header, "header.history", KeyButton.class).doClick(0);

        assertThat(menuClicks).hasValue(1);
        assertThat(historyClicks).hasValue(2);
    }

    @Test
    void keepOnTopToggles() {
        KeyButton toggle = find(header, "header.keepOnTop", KeyButton.class);
        assertThat(header.isKeptOnTop()).isFalse();
        assertThat(toggle.getToolTipText()).isEqualTo(HeaderPanel.KEEP_ON_TOP_TIP);

        toggle.doClick(0);
        assertThat(header.isKeptOnTop()).isTrue();
        assertThat(toggle.getToolTipText()).isEqualTo(HeaderPanel.BACK_TO_WINDOW_TIP);
        assertThat(((VectorIcon) toggle.getIcon()).shape()).isEqualTo(IconShape.BACK_TO_WINDOW);

        toggle.doClick(0);
        assertThat(header.isKeptOnTop()).isFalse();
        assertThat(((VectorIcon) toggle.getIcon()).shape()).isEqualTo(IconShape.KEEP_ON_TOP);
        assertThat(keepOnTop).containsExactly(true, false);
    }

    @Test
    void laysOutTheHistoryButtonOnTheRight() {
        paint(header, 320, Theme.HEADER_HEIGHT);

        KeyButton history = find(header, "header.history", KeyButton.class);
        assertThat(history.getX() + history.getWidth()).isEqualTo(320 - Theme.MARGIN);
        assertThat(header.getPreferredSize().height).isEqualTo(Theme.HEADER_HEIGHT);
    }

    @Test
    void requiresItsHandlers() {
        Runnable none = () -> { };
        assertThatNullPointerException().isThrownBy(() -> new HeaderPanel(null, none, value -> { }));
        assertThatNullPointerException().isThrownBy(() -> new HeaderPanel(none, null, value -> { }));
        assertThatNullPointerException().isThrownBy(() -> new HeaderPanel(none, none, null));
    }
}
