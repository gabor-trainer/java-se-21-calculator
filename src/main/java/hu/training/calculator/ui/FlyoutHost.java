package hu.training.calculator.ui;

import hu.training.calculator.controller.DisplayModel;

import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Container;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import javax.swing.ActionMap;
import javax.swing.InputMap;
import javax.swing.JComponent;
import javax.swing.JPanel;

/**
 * Shows the keypad or one of the flyouts covering it, as the cards of a card layout, and runs
 * their life cycle: opening and toggling, closing with Escape, by picking an item or by a
 * click elsewhere (light dismiss), and closing automatically when the content of the open
 * flyout becomes unavailable.
 *
 * <p>While a flyout is open its navigation keys are bound in a dedicated input map layered over
 * the window's key bindings: Up and Down move the selection, Enter picks it and Escape closes
 * the flyout. When it closes, the layer is emptied, so these keys work the keypad again.
 */
final class FlyoutHost {

    /** The navigation keys of an open flyout and the names of their actions. */
    private static final List<Map.Entry<Shortcut, String>> NAVIGATION = List.of(
            Map.entry(Shortcut.key(KeyEvent.VK_UP), "flyout.previous"),
            Map.entry(Shortcut.key(KeyEvent.VK_DOWN), "flyout.next"),
            Map.entry(Shortcut.key(KeyEvent.VK_ENTER), "flyout.pick"),
            Map.entry(Shortcut.key(KeyEvent.VK_ESCAPE), "flyout.close"));

    private record Flyout(FlyoutSelection selection, Component toggle) {
    }

    private final CardLayout cards = new CardLayout();
    private final JPanel panel = new JPanel(cards);
    private final InputMap navigationKeys;
    private final Runnable afterClose;
    private final Map<Overlay, Flyout> flyouts = new EnumMap<>(Overlay.class);
    private final MouseListener lightDismiss = new MouseAdapter() {
        @Override
        public void mousePressed(MouseEvent event) {
            dismissFrom(event.getComponent());
        }
    };
    private Overlay current = Overlay.NONE;

    /**
     * Creates the host.
     *
     * @param keypad         the card shown while no flyout is open
     * @param navigationKeys the input map layer that holds the navigation keys while a flyout is
     *                       open; it is emptied whenever the flyout closes
     * @param actions        the action map to register the navigation actions in
     * @param afterClose     called after a flyout has closed, such as to give the focus back
     */
    FlyoutHost(JComponent keypad, InputMap navigationKeys, ActionMap actions, Runnable afterClose) {
        this.navigationKeys = Objects.requireNonNull(navigationKeys, "navigationKeys");
        this.afterClose = Objects.requireNonNull(afterClose, "afterClose");
        panel.setName("lowerArea");
        panel.setOpaque(false);
        panel.add(keypad, Overlay.NONE.name());
        actions.put("flyout.previous", Actions.of(() -> selection().move(-1)));
        actions.put("flyout.next", Actions.of(() -> selection().move(1)));
        actions.put("flyout.pick", Actions.of(() -> selection().pick()));
        actions.put("flyout.close", Actions.of(this::close));
    }

    /**
     * Returns the panel showing the keypad or the open flyout.
     *
     * @return the card panel
     */
    JPanel panel() {
        return panel;
    }

    /**
     * Adds a flyout.
     *
     * @param overlay   which flyout it is
     * @param card      the flyout panel
     * @param selection its keyboard selection
     * @param toggle    the button that opens and closes it; pressing it does not light-dismiss it
     */
    void add(Overlay overlay, JComponent card, FlyoutSelection selection, Component toggle) {
        flyouts.put(overlay, new Flyout(Objects.requireNonNull(selection, "selection"), toggle));
        panel.add(card, overlay.name());
    }

    /**
     * Returns the open flyout.
     *
     * @return the open flyout, or {@link Overlay#NONE}
     */
    Overlay current() {
        return current;
    }

    /**
     * Opens a flyout, or closes it if it is already open.
     *
     * @param overlay the flyout
     */
    void toggle(Overlay overlay) {
        if (current == overlay) {
            close();
        } else {
            open(overlay);
        }
    }

    /**
     * Opens a flyout, replacing any open one, with nothing selected.
     *
     * @param overlay the flyout, one that was {@linkplain #add added}
     */
    void open(Overlay overlay) {
        Flyout flyout = Objects.requireNonNull(flyouts.get(overlay), "flyout");
        current = overlay;
        flyout.selection().reset();
        cards.show(panel, overlay.name());
        NAVIGATION.forEach(entry -> navigationKeys.put(entry.getKey().keyStroke(), entry.getValue()));
    }

    /**
     * Closes the open flyout and shows the keypad again.
     */
    void close() {
        current = Overlay.NONE;
        navigationKeys.clear();
        cards.show(panel, Overlay.NONE.name());
        afterClose.run();
    }

    /**
     * Closes the open flyout if its content is no longer available.
     *
     * @param model the current view model
     */
    void update(DisplayModel model) {
        if (!current.isAvailable(model)) {
            close();
        }
    }

    /**
     * Makes a press of the mouse on a component, or on any component inside it, close the open
     * flyout, except a press on the flyout's own toggle button.
     *
     * @param area the component
     */
    void dismissOnPress(Component area) {
        area.addMouseListener(lightDismiss);
        if (area instanceof Container container) {
            for (Component child : container.getComponents()) {
                dismissOnPress(child);
            }
        }
    }

    private void dismissFrom(Component source) {
        if (current != Overlay.NONE && source != flyouts.get(current).toggle()) {
            close();
        }
    }

    private FlyoutSelection selection() {
        return flyouts.get(current).selection();
    }
}
