package hu.training.calculator.ui;

import java.awt.Dimension;
import java.util.Objects;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * The header row: the menu button, the mode title, the keep-on-top toggle and, on the right,
 * the history button.
 */
final class HeaderPanel extends JPanel {

    /** The name of the menu button. */
    static final String MENU_NAME = "Open navigation";
    /** The tool tip of the keep-on-top toggle while the window is not kept on top. */
    static final String KEEP_ON_TOP_TIP = "Keep on top";
    /** The tool tip of the keep-on-top toggle while the window is kept on top. */
    static final String STOP_KEEPING_ON_TOP_TIP = "Stop keeping on top";

    private final KeyButton menuButton = headerButton("header.menu", IconShape.HAMBURGER, MENU_NAME, MENU_NAME);
    private final KeyButton keepOnTopButton = headerButton("header.keepOnTop", IconShape.KEEP_ON_TOP,
            KEEP_ON_TOP_TIP, KEEP_ON_TOP_TIP);
    private final KeyButton historyButton = headerButton("header.history", IconShape.HISTORY,
            PanelShortcut.TOGGLE_HISTORY.description(), PanelShortcut.TOGGLE_HISTORY.toolTip());
    private final Consumer<Boolean> keepOnTopHandler;
    private boolean keptOnTop;

    /**
     * Creates the header.
     *
     * @param onMenu             called when the menu button is clicked
     * @param onHistory          called when the history button is clicked
     * @param keepOnTopSupported whether the window can be kept on top; the toggle is hidden if not
     * @param keepOnTopHandler   called with the new setting when keep-on-top is toggled
     */
    HeaderPanel(Runnable onMenu, Runnable onHistory, boolean keepOnTopSupported,
                Consumer<Boolean> keepOnTopHandler) {
        Objects.requireNonNull(onMenu, "onMenu");
        Objects.requireNonNull(onHistory, "onHistory");
        this.keepOnTopHandler = Objects.requireNonNull(keepOnTopHandler, "keepOnTopHandler");
        setLayout(new BoxLayout(this, BoxLayout.X_AXIS));
        setOpaque(false);
        int vertical = (Theme.HEADER_HEIGHT - Theme.HEADER_BUTTON_HEIGHT) / 2;
        setBorder(BorderFactory.createEmptyBorder(vertical, Theme.MARGIN, vertical, Theme.MARGIN));

        JLabel title = new JLabel("Standard");
        title.setName("header.title");
        title.setFont(Theme.semibold(Theme.TITLE_FONT_SIZE));
        title.setForeground(Theme.TEXT);

        menuButton.addActionListener(event -> onMenu.run());
        historyButton.addActionListener(event -> onHistory.run());
        keepOnTopButton.addActionListener(event -> toggleKeepOnTop());
        keepOnTopButton.setVisible(keepOnTopSupported);

        add(menuButton);
        add(Box.createHorizontalStrut(Theme.MARGIN));
        add(title);
        add(Box.createHorizontalStrut(Theme.TITLE_GAP));
        add(keepOnTopButton);
        add(Box.createHorizontalGlue());
        add(historyButton);
    }

    /**
     * Returns the button that toggles the menu flyout.
     *
     * @return the menu button
     */
    KeyButton menuButton() {
        return menuButton;
    }

    /**
     * Returns the button that toggles the history flyout.
     *
     * @return the history button
     */
    KeyButton historyButton() {
        return historyButton;
    }

    /**
     * Tells whether the window is kept on top.
     *
     * @return {@code true} if keep-on-top is on
     */
    boolean isKeptOnTop() {
        return keptOnTop;
    }

    private void toggleKeepOnTop() {
        keptOnTop = !keptOnTop;
        String toolTip = keptOnTop ? STOP_KEEPING_ON_TOP_TIP : KEEP_ON_TOP_TIP;
        keepOnTopButton.setIcon(new VectorIcon(keptOnTop ? IconShape.BACK_TO_WINDOW : IconShape.KEEP_ON_TOP));
        keepOnTopButton.setToolTipText(toolTip);
        keepOnTopButton.getAccessibleContext().setAccessibleName(toolTip);
        keepOnTopHandler.accept(keptOnTop);
    }

    private static KeyButton headerButton(String name, IconShape shape, String accessibleName, String toolTip) {
        KeyButton button = new KeyButton(ButtonStyle.FLAT);
        button.setName(name);
        button.setIcon(new VectorIcon(shape));
        button.setToolTipText(toolTip);
        button.getAccessibleContext().setAccessibleName(accessibleName);
        Dimension size = new Dimension(Theme.HEADER_BUTTON_WIDTH, Theme.HEADER_BUTTON_HEIGHT);
        button.setPreferredSize(size);
        button.setMinimumSize(size);
        button.setMaximumSize(size);
        return button;
    }
}
