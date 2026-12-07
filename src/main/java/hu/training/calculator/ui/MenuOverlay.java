package hu.training.calculator.ui;

import hu.training.calculator.controller.DisplayModel;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.util.Objects;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.SwingConstants;

/**
 * The navigation flyout opened by the menu button, offering undo and redo.
 */
final class MenuOverlay extends RoundedPanel {

    private static final int ITEM_HEIGHT = 40;
    private static final int PADDING = 12;

    private final Item undoItem;
    private final Item redoItem;

    /**
     * Creates the menu.
     *
     * @param onUndo called when undo is chosen
     * @param onRedo called when redo is chosen
     */
    MenuOverlay(Runnable onUndo, Runnable onRedo) {
        super(null);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setName("overlay.menu");
        setBorder(BorderFactory.createEmptyBorder(Theme.MARGIN, Theme.MARGIN, Theme.MARGIN, Theme.MARGIN));
        undoItem = new Item("menu.undo", "Undo", "Ctrl+Z", onUndo);
        redoItem = new Item("menu.redo", "Redo", "Ctrl+Y", onRedo);
        add(undoItem);
        add(redoItem);
        add(Box.createVerticalGlue());
    }

    /**
     * Enables the items that can be used.
     *
     * @param model the current view model
     */
    void update(DisplayModel model) {
        undoItem.setAvailable(model.canUndo());
        redoItem.setAvailable(model.canRedo());
    }

    /**
     * A menu item: its title on the left and its shortcut, in grey, on the right.
     */
    static final class Item extends KeyButton {

        private final JLabel shortcut;

        Item(String name, String title, String shortcutText, Runnable action) {
            super(ButtonStyle.FLAT);
            Objects.requireNonNull(action, "action");
            setName(name);
            setText(title);
            setFont(Theme.regular(Theme.BODY_FONT_SIZE));
            setHorizontalAlignment(SwingConstants.LEFT);
            setLayout(new BorderLayout());
            setBorder(BorderFactory.createEmptyBorder(0, PADDING, 0, PADDING));
            shortcut = new JLabel(shortcutText);
            shortcut.setName(name + ".shortcut");
            shortcut.setFont(Theme.regular(Theme.BODY_FONT_SIZE));
            add(shortcut, BorderLayout.EAST);
            setPreferredSize(new Dimension(0, ITEM_HEIGHT));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, ITEM_HEIGHT));
            setAlignmentX(LEFT_ALIGNMENT);
            addActionListener(event -> action.run());
            setAvailable(true);
        }

        /**
         * Enables or disables the item, greying its shortcut with it.
         *
         * @param available whether the item can be used
         */
        void setAvailable(boolean available) {
            setEnabled(available);
            shortcut.setForeground(available ? Theme.TEXT_SECONDARY : Theme.TEXT_DISABLED);
        }
    }
}
