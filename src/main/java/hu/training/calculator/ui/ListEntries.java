package hu.training.calculator.ui;

import hu.training.calculator.controller.HistoryItem;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.SwingConstants;

/**
 * Builds the entries of the history and memory lists: right-aligned values, as in the
 * Windows calculator.
 */
final class ListEntries {

    private static final int VERTICAL_PADDING = 8;
    private static final int HORIZONTAL_PADDING = 12;

    private ListEntries() {
    }

    /**
     * Builds a history entry: the expression in small grey text above the large result.
     *
     * @param item the history item
     * @return the entry
     */
    static KeyButton history(HistoryItem item) {
        KeyButton entry = entry();
        entry.setLayout(new BorderLayout());
        entry.setToolTipText(item.expression() + " " + item.result());
        entry.add(label(item.expression(), Theme.regular(Theme.BODY_FONT_SIZE), Theme.TEXT_SECONDARY),
                BorderLayout.NORTH);
        entry.add(label(item.result(), Theme.semibold(Theme.LIST_VALUE_FONT_SIZE), Theme.TEXT), BorderLayout.CENTER);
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
        entry.setBorder(BorderFactory.createEmptyBorder(VERTICAL_PADDING, HORIZONTAL_PADDING, VERTICAL_PADDING,
                HORIZONTAL_PADDING));
        return entry;
    }

    private static JLabel label(String text, Font font, Color color) {
        JLabel label = new JLabel(text, SwingConstants.RIGHT);
        label.setFont(font);
        label.setForeground(color);
        return label;
    }
}
