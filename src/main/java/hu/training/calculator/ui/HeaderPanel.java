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

    /** The tool tip of the keep-on-top toggle while the window is normal. */
    static final String KEEP_ON_TOP_TIP = "Keep on top";
    /** The tool tip of the keep-on-top toggle while the window is kept on top. */
    static final String BACK_TO_WINDOW_TIP = "Back to full view";

    private static final int TITLE_GAP = 8;

    private final KeyButton menuButton = headerButton("header.menu", IconShape.HAMBURGER, "Open navigation");
    private final KeyButton keepOnTopButton = headerButton("header.keepOnTop", IconShape.KEEP_ON_TOP,
            KEEP_ON_TOP_TIP);
    private final KeyButton historyButton = headerButton("header.history", IconShape.HISTORY,
            "Open history flyout (Ctrl+H)");
    private final Consumer<Boolean> keepOnTopHandler;
    private boolean keptOnTop;

    /**
     * Creates the header.
     *
     * @param onMenu           called when the menu button is clicked
     * @param onHistory        called when the history button is clicked
     * @param keepOnTopHandler called with the new setting when keep-on-top is toggled
     */
    HeaderPanel(Runnable onMenu, Runnable onHistory, Consumer<Boolean> keepOnTopHandler) {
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

        add(menuButton);
        add(Box.createHorizontalStrut(Theme.MARGIN));
        add(title);
        add(Box.createHorizontalStrut(TITLE_GAP));
        add(keepOnTopButton);
        add(Box.createHorizontalGlue());
        add(historyButton);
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
        keepOnTopButton.setIcon(new VectorIcon(keptOnTop ? IconShape.BACK_TO_WINDOW : IconShape.KEEP_ON_TOP));
        keepOnTopButton.setToolTipText(keptOnTop ? BACK_TO_WINDOW_TIP : KEEP_ON_TOP_TIP);
        keepOnTopHandler.accept(keptOnTop);
    }

    private static KeyButton headerButton(String name, IconShape shape, String toolTip) {
        KeyButton button = new KeyButton(ButtonStyle.FLAT);
        button.setName(name);
        button.setIcon(new VectorIcon(shape));
        button.setToolTipText(toolTip);
        Dimension size = new Dimension(Theme.HEADER_BUTTON_WIDTH, Theme.HEADER_BUTTON_HEIGHT);
        button.setPreferredSize(size);
        button.setMinimumSize(size);
        button.setMaximumSize(size);
        return button;
    }
}
