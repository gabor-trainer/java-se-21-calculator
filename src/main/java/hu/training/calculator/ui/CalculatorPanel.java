package hu.training.calculator.ui;

import hu.training.calculator.command.BasicCommand;
import hu.training.calculator.command.Command;
import hu.training.calculator.command.HistoryRecallCommand;
import hu.training.calculator.command.MemoryRecallCommand;
import hu.training.calculator.controller.CalculatorController;
import hu.training.calculator.controller.CalculatorListener;
import hu.training.calculator.controller.DisplayModel;
import hu.training.calculator.controller.HistoryItem;
import hu.training.calculator.core.NumberFormatter;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;
import javax.swing.ActionMap;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.ComponentInputMap;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 * The calculator window content, the view of the MVC design. It observes the controller while
 * it is displayable, renders every new view model, and turns clicks and key presses into
 * commands.
 *
 * <p>From top to bottom it shows the header, the display, the memory row and the keypad. The
 * history, memory and menu flyouts replace the keypad while open; a {@link FlyoutHost} runs
 * them.
 */
public final class CalculatorPanel extends JPanel {

    /** The window title. */
    public static final String TITLE = "Calculator";

    private final CalculatorController controller;
    private final CalculatorListener listener = this::render;
    private final DisplayPanel display = new DisplayPanel();
    private final HeaderPanel header;
    private final KeyGroup keypad;
    private final KeyGroup memoryKeys;
    private final KeyButton memoryListButton = new KeyButton(ButtonStyle.FLAT);
    private final ListOverlay<HistoryItem> historyOverlay;
    private final ListOverlay<String> memoryOverlay;
    private final MenuOverlay menuOverlay;
    private final FlyoutHost flyouts;

    /**
     * Creates the view and its controller, both from the same formatter, so the decimal key
     * always shows the separator the display uses.
     *
     * @param formatter          formats the numbers
     * @param keepOnTopSupported whether the window can be kept on top
     * @param keepOnTopHandler   applies the keep-on-top setting to the window
     * @return the view
     */
    public static CalculatorPanel create(NumberFormatter formatter, boolean keepOnTopSupported,
                                         Consumer<Boolean> keepOnTopHandler) {
        return new CalculatorPanel(CalculatorController.create(formatter), formatter.decimalSeparator(),
                keepOnTopSupported, keepOnTopHandler);
    }

    /**
     * Creates the view and shows the current state of the controller.
     *
     * @param controller         the controller
     * @param decimalSeparator   the decimal separator shown on its key
     * @param keepOnTopSupported whether the window can be kept on top
     * @param keepOnTopHandler   applies the keep-on-top setting to the window
     */
    CalculatorPanel(CalculatorController controller, char decimalSeparator, boolean keepOnTopSupported,
                    Consumer<Boolean> keepOnTopHandler) {
        super(new BorderLayout());
        this.controller = Objects.requireNonNull(controller, "controller");
        List<KeySpec> keypadSpecs = KeySpecs.keypad(decimalSeparator);
        List<KeySpec> memorySpecs = KeySpecs.memory();
        KeypadFactory factory = new KeypadFactory(controller::execute);
        keypad = factory.createGroup(keypadSpecs, Theme.keyFont());
        memoryKeys = factory.createGroup(memorySpecs, Theme.memoryFont());

        ComponentInputMap keys = new ComponentInputMap(this);
        ComponentInputMap flyoutKeys = new ComponentInputMap(this);
        flyoutKeys.setParent(keys);
        setInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW, flyoutKeys);
        ActionMap actions = getActionMap();
        flyouts = new FlyoutHost(createKeypad(keypadSpecs.size() / KeySpecs.COLUMNS), flyoutKeys, actions,
                this::requestFocusInWindow);
        flyouts.panel().setBorder(BorderFactory.createEmptyBorder(Theme.KEY_GAP, Theme.MARGIN, Theme.MARGIN,
                Theme.MARGIN));

        header = new HeaderPanel(() -> flyouts.toggle(Overlay.MENU), () -> flyouts.toggle(Overlay.HISTORY),
                keepOnTopSupported, keepOnTopHandler);
        historyOverlay = new ListOverlay<>("overlay.history", "There's no history yet", "Clear history",
                ListEntries::history,
                index -> closeAndExecute(new HistoryRecallCommand(index)),
                () -> controller.execute(BasicCommand.HISTORY_CLEAR));
        memoryOverlay = new ListOverlay<>("overlay.memory", "There's nothing saved in memory",
                "Clear all memory", ListEntries::memory,
                index -> closeAndExecute(new MemoryRecallCommand(index)),
                () -> controller.execute(BasicCommand.MEMORY_CLEAR));
        menuOverlay = new MenuOverlay(() -> closeAndRun(controller::undo), () -> closeAndRun(controller::redo));
        JPanel memoryRow = createMemoryRow(memorySpecs.size() + 1);
        flyouts.add(Overlay.HISTORY, historyOverlay, historyOverlay.selection(), header.historyButton());
        flyouts.add(Overlay.MEMORY, memoryOverlay, memoryOverlay.selection(), memoryListButton);
        flyouts.add(Overlay.MENU, menuOverlay, menuOverlay.selection(), header.menuButton());
        flyouts.dismissOnPress(header);
        flyouts.dismissOnPress(display);
        flyouts.dismissOnPress(memoryRow);

        setName("calculator");
        setBackground(Theme.BACKGROUND);
        setPreferredSize(new Dimension(Theme.CONTENT_WIDTH, Theme.CONTENT_HEIGHT));
        setFocusable(true);
        add(createTop(memoryRow), BorderLayout.NORTH);
        add(flyouts.panel(), BorderLayout.CENTER);
        keypad.bindKeys(keys, actions);
        memoryKeys.bindKeys(keys, actions);
        bindPanelShortcuts(keys, actions);

        render(controller.model());
    }

    /**
     * Starts observing the controller when the panel joins a window, and shows the current
     * state in case it changed meanwhile.
     */
    @Override
    public void addNotify() {
        super.addNotify();
        controller.addListener(listener);
        render(controller.model());
    }

    /**
     * Stops observing the controller when the panel leaves its window, so a discarded view is
     * not kept alive by the controller.
     */
    @Override
    public void removeNotify() {
        controller.removeListener(listener);
        super.removeNotify();
    }

    /**
     * Returns the open flyout.
     *
     * @return the flyout shown instead of the keypad, or {@link Overlay#NONE}
     */
    Overlay overlay() {
        return flyouts.current();
    }

    /**
     * Tells whether the window is kept on top.
     *
     * @return {@code true} if keep-on-top is on
     */
    boolean isKeptOnTop() {
        return header.isKeptOnTop();
    }

    private void render(DisplayModel model) {
        display.update(model);
        keypad.update(model);
        memoryKeys.update(model);
        memoryListButton.setEnabled(Overlay.MEMORY.isAvailable(model));
        historyOverlay.setItems(model.history());
        memoryOverlay.setItems(model.memory());
        menuOverlay.update(model);
        flyouts.update(model);
    }

    private JPanel createTop(JPanel memoryRow) {
        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setOpaque(false);
        top.add(header);
        top.add(display);
        top.add(memoryRow);
        return top;
    }

    private JPanel createMemoryRow(int columns) {
        memoryListButton.setName("memory.list");
        memoryListButton.setText("M");
        memoryListButton.setIcon(new VectorIcon(IconShape.CHEVRON_DOWN, Theme.CHEVRON_SIZE));
        memoryListButton.setHorizontalTextPosition(SwingConstants.LEADING);
        memoryListButton.setIconTextGap(Theme.MEMORY_LIST_ICON_GAP);
        memoryListButton.setFont(Theme.memoryFont());
        memoryListButton.setToolTipText("Memory");
        memoryListButton.getAccessibleContext().setAccessibleName("Memory list");
        memoryListButton.addActionListener(event -> flyouts.toggle(Overlay.MEMORY));

        JPanel row = new JPanel(new GridLayout(1, columns));
        row.setName("memoryRow");
        row.setOpaque(false);
        row.setBorder(BorderFactory.createEmptyBorder(0, Theme.MARGIN, 0, Theme.MARGIN));
        memoryKeys.buttons().forEach(row::add);
        row.add(memoryListButton);
        row.setPreferredSize(new Dimension(0, Theme.MEMORY_ROW_HEIGHT));
        return row;
    }

    private JPanel createKeypad(int rows) {
        JPanel keys = new JPanel(new GridLayout(rows, KeySpecs.COLUMNS, Theme.KEY_GAP, Theme.KEY_GAP));
        keys.setName("keypad");
        keys.setOpaque(false);
        keypad.buttons().forEach(keys::add);
        return keys;
    }

    private void bindPanelShortcuts(ComponentInputMap keys, ActionMap actions) {
        Map<PanelShortcut, Runnable> handlers = new EnumMap<>(PanelShortcut.class);
        handlers.put(PanelShortcut.UNDO, controller::undo);
        handlers.put(PanelShortcut.REDO, controller::redo);
        handlers.put(PanelShortcut.TOGGLE_HISTORY, () -> flyouts.toggle(Overlay.HISTORY));
        handlers.forEach((shortcut, handler) -> {
            keys.put(shortcut.shortcut().keyStroke(), shortcut.name());
            actions.put(shortcut.name(), Actions.of(handler));
        });
    }

    private void closeAndExecute(Command command) {
        closeAndRun(() -> controller.execute(command));
    }

    private void closeAndRun(Runnable task) {
        flyouts.close();
        task.run();
    }
}
