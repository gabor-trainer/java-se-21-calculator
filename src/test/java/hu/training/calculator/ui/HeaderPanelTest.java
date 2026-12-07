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

@OnEdt
class HeaderPanelTest {

    private final AtomicInteger menuClicks = new AtomicInteger();
    private final AtomicInteger historyClicks = new AtomicInteger();
    private final List<Boolean> keepOnTop = new ArrayList<>();
    private final HeaderPanel header = new HeaderPanel(menuClicks::incrementAndGet, historyClicks::incrementAndGet,
            true, keepOnTop::add);

    @Test
    void showsTheModeTitle() {
        JLabel title = find(header, "header.title", JLabel.class);

        assertThat(title.getText()).isEqualTo("Standard");
        assertThat(title.getFont().getSize2D()).isEqualTo(Theme.TITLE_FONT_SIZE);
    }

    @Test
    void forwardsMenuAndHistoryClicks() {
        header.menuButton().doClick(0);
        header.historyButton().doClick(0);
        header.historyButton().doClick(0);

        assertThat(menuClicks).hasValue(1);
        assertThat(historyClicks).hasValue(2);
        assertThat(header.menuButton().getName()).isEqualTo("header.menu");
        assertThat(header.historyButton().getName()).isEqualTo("header.history");
    }

    @Test
    void iconButtonsHaveAccessibleNamesAndToolTips() {
        assertThat(header.menuButton().getAccessibleContext().getAccessibleName()).isEqualTo(HeaderPanel.MENU_NAME);
        assertThat(header.historyButton().getAccessibleContext().getAccessibleName()).isEqualTo("History");
        assertThat(header.historyButton().getToolTipText()).isEqualTo(PanelShortcut.TOGGLE_HISTORY.toolTip());
        assertThat(toggle().getAccessibleContext().getAccessibleName()).isEqualTo(HeaderPanel.KEEP_ON_TOP_TIP);
    }

    @Test
    void keepOnTopToggles() {
        KeyButton toggle = toggle();
        assertThat(header.isKeptOnTop()).isFalse();
        assertThat(toggle.isVisible()).isTrue();

        toggle.doClick(0);
        assertThat(header.isKeptOnTop()).isTrue();
        assertThat(toggle.getToolTipText()).isEqualTo(HeaderPanel.STOP_KEEPING_ON_TOP_TIP);
        assertThat(toggle.getAccessibleContext().getAccessibleName()).isEqualTo(HeaderPanel.STOP_KEEPING_ON_TOP_TIP);
        assertThat(((VectorIcon) toggle.getIcon()).shape()).isEqualTo(IconShape.BACK_TO_WINDOW);

        toggle.doClick(0);
        assertThat(header.isKeptOnTop()).isFalse();
        assertThat(toggle.getToolTipText()).isEqualTo(HeaderPanel.KEEP_ON_TOP_TIP);
        assertThat(((VectorIcon) toggle.getIcon()).shape()).isEqualTo(IconShape.KEEP_ON_TOP);
        assertThat(keepOnTop).containsExactly(true, false);
    }

    @Test
    void hidesKeepOnTopWhereTheWindowCannotStayOnTop() {
        HeaderPanel unsupported = new HeaderPanel(() -> { }, () -> { }, false, keepOnTop::add);

        assertThat(find(unsupported, "header.keepOnTop", KeyButton.class).isVisible()).isFalse();
    }

    @Test
    void laysOutTheHistoryButtonOnTheRight() {
        paint(header, Theme.CONTENT_WIDTH, Theme.HEADER_HEIGHT);

        KeyButton history = header.historyButton();
        assertThat(history.getX() + history.getWidth()).isEqualTo(Theme.CONTENT_WIDTH - Theme.MARGIN);
        assertThat(header.getPreferredSize().height).isEqualTo(Theme.HEADER_HEIGHT);
    }

    @Test
    void requiresItsHandlers() {
        Runnable none = () -> { };
        assertThatNullPointerException().isThrownBy(() -> new HeaderPanel(null, none, true, value -> { }));
        assertThatNullPointerException().isThrownBy(() -> new HeaderPanel(none, null, true, value -> { }));
        assertThatNullPointerException().isThrownBy(() -> new HeaderPanel(none, none, true, null));
    }

    private KeyButton toggle() {
        return find(header, "header.keepOnTop", KeyButton.class);
    }
}
