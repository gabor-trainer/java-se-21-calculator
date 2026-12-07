package hu.training.calculator.ui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Rectangle;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.IntConsumer;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;

/**
 * A flyout listing items, such as the history or the memory: clicking an entry selects it, the
 * bin button clears the list, and an explanatory text stands in for an empty list.
 *
 * @param <T> the item type
 */
final class ListOverlay<T> extends RoundedPanel {

    private static final String EMPTY_CARD = "empty";
    private static final String LIST_CARD = "list";
    private static final int PADDING = 12;
    private static final int SCROLL_UNIT = 16;

    private final String name;
    private final Function<T, KeyButton> entryFactory;
    private final IntConsumer onSelect;
    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final EntryList entries = new EntryList();
    private final KeyButton clearButton = new KeyButton(ButtonStyle.FLAT);

    /**
     * Creates a flyout.
     *
     * @param name         the component name, also the prefix of the entry names
     * @param emptyText    the text shown while the list is empty
     * @param clearTip     the tool tip of the bin button
     * @param entryFactory builds the entry of an item
     * @param onSelect     called with the index of a clicked entry
     * @param onClear      called when the bin button is clicked
     */
    ListOverlay(String name, String emptyText, String clearTip, Function<T, KeyButton> entryFactory,
                IntConsumer onSelect, Runnable onClear) {
        super(new BorderLayout());
        this.name = Objects.requireNonNull(name, "name");
        this.entryFactory = Objects.requireNonNull(entryFactory, "entryFactory");
        this.onSelect = Objects.requireNonNull(onSelect, "onSelect");
        Objects.requireNonNull(onClear, "onClear");
        setName(name);
        setBorder(BorderFactory.createEmptyBorder(Theme.MARGIN, 0, Theme.MARGIN, Theme.MARGIN));

        JLabel emptyLabel = new JLabel(emptyText);
        emptyLabel.setName(name + ".empty");
        emptyLabel.setFont(Theme.regular(Theme.BODY_FONT_SIZE));
        emptyLabel.setForeground(Theme.TEXT);
        emptyLabel.setVerticalAlignment(SwingConstants.TOP);
        emptyLabel.setBorder(BorderFactory.createEmptyBorder(PADDING, PADDING + Theme.MARGIN, PADDING, PADDING));

        JScrollPane scroll = new JScrollPane(entries, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(SCROLL_UNIT);

        content.setOpaque(false);
        content.add(emptyLabel, EMPTY_CARD);
        content.add(scroll, LIST_CARD);

        clearButton.setName(name + ".clear");
        clearButton.setIcon(new VectorIcon(IconShape.TRASH));
        clearButton.setToolTipText(clearTip);
        clearButton.setPreferredSize(new Dimension(Theme.HEADER_BUTTON_WIDTH, Theme.HEADER_BUTTON_HEIGHT));
        clearButton.addActionListener(event -> onClear.run());
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        footer.setOpaque(false);
        footer.add(clearButton);

        add(content, BorderLayout.CENTER);
        add(footer, BorderLayout.SOUTH);
        setItems(List.of());
    }

    /**
     * Shows the items.
     *
     * @param items the items, in display order
     */
    void setItems(List<T> items) {
        entries.removeAll();
        for (int i = 0; i < items.size(); i++) {
            int index = i;
            KeyButton entry = entryFactory.apply(items.get(i));
            entry.setName(name + ".item." + i);
            entry.setMaximumSize(new Dimension(Integer.MAX_VALUE, entry.getPreferredSize().height));
            entry.addActionListener(event -> onSelect.accept(index));
            entries.add(entry);
        }
        entries.revalidate();
        entries.repaint();
        cards.show(content, items.isEmpty() ? EMPTY_CARD : LIST_CARD);
        clearButton.setVisible(!items.isEmpty());
    }

    /**
     * The vertical list of entries; it follows the width of the viewport so long entries are
     * shortened rather than scrolled sideways.
     */
    static final class EntryList extends JPanel implements Scrollable {

        EntryList() {
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(0, Theme.MARGIN, 0, 0));
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
            return SCROLL_UNIT;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
            return visibleRect.height;
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }
}
