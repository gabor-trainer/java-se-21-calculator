package hu.training.calculator.ui;

import hu.training.calculator.controller.HistoryItem;

import java.awt.BorderLayout;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.SwingConstants;

/**
 * Builds the entries of the history and memory lists: right-aligned values, as in the
 * Windows calculator.
 */
final class ListEntries {

    private ListEntries() {
    }

    /**
     * Builds a history entry: the expression in small grey text above the large result. Both
     * labels take the pressed and disabled colours of the entry.
     *
     * @param item the history item
     * @return the entry
     */
    static KeyButton history(HistoryItem item) {
        String description = item.expression() + " " + item.result();
        KeyButton entry = entry();
        entry.setLayout(new BorderLayout());
        entry.setToolTipText(description);
        entry.getAccessibleContext().setAccessibleName(description);
        JLabel expression = label("entry.expression", item.expression(), Theme.regular(Theme.BODY_FONT_SIZE));
        JLabel result = label("entry.result", item.result(), Theme.semibold(Theme.LIST_VALUE_FONT_SIZE));
        entry.followState(expression, Theme.SECONDARY_TEXT);
        entry.followState(result, Theme.PRIMARY_TEXT);
        entry.add(expression, BorderLayout.NORTH);
        entry.add(result, BorderLayout.CENTER);
        return entry;
    }

    /**
     * Builds a memory entry: the stored value in large text.
     *
     * @param value the formatted value
     * @return the entry
     */
    static KeyButton memory(String value) {
        KeyButton entry = entry();
        entry.setText(value);
        entry.setFont(Theme.semibold(Theme.LIST_VALUE_FONT_SIZE));
        return entry;
    }

    private static KeyButton entry() {
        KeyButton entry = new KeyButton(ButtonStyle.FLAT);
        entry.setHorizontalAlignment(SwingConstants.RIGHT);
        entry.setBorder(BorderFactory.createEmptyBorder(Theme.LIST_ENTRY_VERTICAL_PADDING,
                Theme.LIST_ENTRY_HORIZONTAL_PADDING, Theme.LIST_ENTRY_VERTICAL_PADDING,
                Theme.LIST_ENTRY_HORIZONTAL_PADDING));
        return entry;
    }

    private static JLabel label(String name, String text, Font font) {
        JLabel label = new JLabel(text, SwingConstants.RIGHT);
        label.setName(name);
        label.setFont(font);
        return label;
    }
}
