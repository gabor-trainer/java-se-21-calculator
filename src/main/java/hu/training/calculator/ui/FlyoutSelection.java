package hu.training.calculator.ui;

import java.awt.Rectangle;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;
import javax.swing.AbstractButton;

/**
 * The keyboard selection of a flyout: Up and Down move it over the enabled items, showing the
 * selected one with its hover look, and Enter picks it.
 */
final class FlyoutSelection {

    private final Supplier<List<? extends AbstractButton>> items;
    private AbstractButton selected;

    /**
     * Creates a selection.
     *
     * @param items supplies the current items, from top to bottom
     */
    FlyoutSelection(Supplier<List<? extends AbstractButton>> items) {
        this.items = Objects.requireNonNull(items, "items");
    }

    /**
     * Moves the selection to the next enabled item in a direction; stays put at the ends.
     *
     * @param direction {@code 1} for down, {@code -1} for up
     */
    void move(int direction) {
        List<? extends AbstractButton> buttons = items.get();
        int current = selected == null ? -1 : buttons.indexOf(selected);
        int next = current + direction;
        while (next >= 0 && next < buttons.size() && !buttons.get(next).isEnabled()) {
            next += direction;
        }
        if (next >= 0 && next < buttons.size()) {
            select(buttons.get(next));
        }
    }

    /**
     * Clicks the selected item, if any.
     */
    void pick() {
        if (selected != null) {
            selected.doClick(0);
        }
    }

    /**
     * Clears the selection.
     */
    void reset() {
        select(null);
    }

    /**
     * Returns the selected item.
     *
     * @return the selected item, or {@code null} if none
     */
    AbstractButton selected() {
        return selected;
    }

    private void select(AbstractButton button) {
        if (selected != null) {
            selected.getModel().setRollover(false);
        }
        selected = button;
        if (button != null) {
            button.getModel().setRollover(true);
            button.scrollRectToVisible(new Rectangle(button.getSize()));
        }
    }
}
