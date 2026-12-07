package hu.training.calculator.ui;

import hu.training.calculator.controller.DisplayModel;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.util.List;
import java.util.Objects;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.SwingConstants;

/**
 * The navigation flyout opened by the menu button, offering undo and redo with their
 * shortcuts.
 */
final class MenuOverlay extends RoundedPanel {

    private final KeyButton undoItem;
    private final KeyButton redoItem;
    private final FlyoutSelection selection;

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
        undoItem = item("menu.undo", PanelShortcut.UNDO, onUndo);
        redoItem = item("menu.redo", PanelShortcut.REDO, onRedo);
        selection = new FlyoutSelection(() -> List.of(undoItem, redoItem));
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
        undoItem.setEnabled(model.canUndo());
        redoItem.setEnabled(model.canRedo());
    }

    /**
     * Returns the keyboard selection of the items.
     *
     * @return the selection
     */
    FlyoutSelection selection() {
        return selection;
    }

    /**
     * Builds an item: the action on the left and its shortcut, in grey, on the right; both
     * follow the pressed and disabled colours of the item.
     */
    private static KeyButton item(String name, PanelShortcut action, Runnable task) {
        Objects.requireNonNull(task, "task");
        KeyButton item = new KeyButton(ButtonStyle.FLAT);
        item.setName(name);
        item.setText(action.description());
        item.setToolTipText(action.toolTip());
        item.setFont(Theme.regular(Theme.BODY_FONT_SIZE));
        item.setHorizontalAlignment(SwingConstants.LEFT);
        item.setLayout(new BorderLayout());
        item.setBorder(BorderFactory.createEmptyBorder(0, Theme.MENU_ITEM_PADDING, 0, Theme.MENU_ITEM_PADDING));
        JLabel shortcut = new JLabel(action.shortcut().text());
        shortcut.setName(name + ".shortcut");
        shortcut.setFont(Theme.regular(Theme.BODY_FONT_SIZE));
        item.followState(shortcut, Theme.SECONDARY_TEXT);
        item.add(shortcut, BorderLayout.EAST);
        item.setPreferredSize(new Dimension(0, Theme.MENU_ITEM_HEIGHT));
        item.setMaximumSize(new Dimension(Integer.MAX_VALUE, Theme.MENU_ITEM_HEIGHT));
        item.setAlignmentX(LEFT_ALIGNMENT);
        item.addActionListener(event -> task.run());
        return item;
    }
}
