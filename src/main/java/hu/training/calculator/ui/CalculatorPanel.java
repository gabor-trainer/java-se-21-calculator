package hu.training.calculator.ui;

import hu.training.calculator.command.BasicCommand;
import hu.training.calculator.command.Command;
import hu.training.calculator.command.HistoryRecallCommand;
import hu.training.calculator.command.MemoryRecallCommand;
import hu.training.calculator.controller.CalculatorController;
import hu.training.calculator.controller.CalculatorListener;
import hu.training.calculator.controller.DisplayModel;
import hu.training.calculator.controller.HistoryItem;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.util.Objects;
import java.util.function.Consumer;
import javax.swing.ActionMap;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.InputMap;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;

/**
 * The calculator window content, the view of the MVC design. It observes the controller and
 * renders every new view model, and turns clicks and key presses into commands.
 *
 * <p>From top to bottom it shows the header, the display, the memory row and the keypad. The
 * history, memory and menu flyouts replace the keypad, through a card layout, while open.
 */
public final class CalculatorPanel extends JPanel implements CalculatorListener {

    /** The preferred size of the content, as the Windows 11 calculator opens. */
    static final Dimension PREFERRED_SIZE = new Dimension(320, 470);

    private static final int KEYPAD_ROWS = 6;
    private static final int MEMORY_COLUMNS = 6;
    private static final int CHEVRON_SIZE = 10;

    private final CalculatorController controller;
    private final DisplayPanel display = new DisplayPanel();
    private final HeaderPanel header;
    private final KeyGroup keypad;
    private final KeyGroup memoryKeys;
    private final KeyButton memoryListButton = new KeyButton(ButtonStyle.FLAT);
    private final ListOverlay<HistoryItem> historyOverlay;
    private final ListOverlay<String> memoryOverlay;
    private final MenuOverlay menuOverlay;
    private final CardLayout cards = new CardLayout();
    private final JPanel lowerArea = new JPanel(cards);
    private Overlay overlay = Overlay.NONE;

    /**
     * Creates the view, registers it with the controller and shows the current state.
     *
     * @param controller       the controller
     * @param decimalSeparator the decimal separator shown on its key
     * @param keepOnTopHandler applies the keep-on-top setting to the window
     */
    public CalculatorPanel(CalculatorController controller, char decimalSeparator,
                           Consumer<Boolean> keepOnTopHandler) {
        super(new BorderLayout());
        this.controller = Objects.requireNonNull(controller, "controller");
        Consumer<Command> executor = controller::execute;
        KeypadFactory factory = new KeypadFactory(executor);
        keypad = factory.createGroup(KeySpecs.keypad(decimalSeparator), Theme.regular(Theme.KEY_FONT_SIZE));
        memoryKeys = factory.createGroup(KeySpecs.memory(), Theme.regular(Theme.MEMORY_FONT_SIZE));
        header = new HeaderPanel(() -> toggleOverlay(Overlay.MENU), () -> toggleOverlay(Overlay.HISTORY),
                keepOnTopHandler);
        historyOverlay = new ListOverlay<>("overlay.history", "There's no history yet", "Clear history",
                ListEntries::history,
                index -> select(new HistoryRecallCommand(index)),
                () -> controller.execute(BasicCommand.HISTORY_CLEAR));
        memoryOverlay = new ListOverlay<>("overlay.memory", "There's nothing saved in memory",
                "Clear all memory", ListEntries::memory,
                index -> select(new MemoryRecallCommand(index)),
                () -> controller.execute(BasicCommand.MEMORY_CLEAR));
        menuOverlay = new MenuOverlay(() -> afterClosing(controller::undo), () -> afterClosing(controller::redo));

        setName("calculator");
        setBackground(Theme.BACKGROUND);
        setPreferredSize(PREFERRED_SIZE);
        setFocusable(true);
        add(createTop(), BorderLayout.NORTH);
        add(createLowerArea(), BorderLayout.CENTER);
        bindKeys();

        controller.addListener(this);
        calculatorChanged(controller.model());
    }

    @Override
    public void calculatorChanged(DisplayModel model) {
        display.update(model);
        keypad.update(model);
        memoryKeys.update(model);
        boolean memoryListAvailable = EnablePolicy.MEMORY.isEnabled(model);
        memoryListButton.setEnabled(memoryListAvailable);
        historyOverlay.setItems(model.history());
        memoryOverlay.setItems(model.memory());
        menuOverlay.update(model);
        if (overlay == Overlay.MEMORY && !memoryListAvailable) {
            showOverlay(Overlay.NONE);
        }
    }

    /**
     * Returns the open flyout.
     *
     * @return the flyout shown instead of the keypad, or {@link Overlay#NONE}
     */
    Overlay overlay() {
        return overlay;
    }

    /**
     * Tells whether the window is kept on top.
     *
     * @return {@code true} if keep-on-top is on
     */
    boolean isKeptOnTop() {
        return header.isKeptOnTop();
    }

    private JPanel createTop() {
        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setOpaque(false);
        top.add(header);
        top.add(display);
        top.add(createMemoryRow());
        return top;
    }

    private JPanel createMemoryRow() {
        memoryListButton.setName("memory.list");
        memoryListButton.setText("M");
        memoryListButton.setIcon(new VectorIcon(IconShape.CHEVRON_DOWN, CHEVRON_SIZE));
        memoryListButton.setHorizontalTextPosition(SwingConstants.LEADING);
        memoryListButton.setIconTextGap(1);
        memoryListButton.setFont(Theme.regular(Theme.MEMORY_FONT_SIZE));
        memoryListButton.setToolTipText("Memory");
        memoryListButton.addActionListener(event -> toggleOverlay(Overlay.MEMORY));

        JPanel row = new JPanel(new GridLayout(1, MEMORY_COLUMNS));
        row.setName("memoryRow");
        row.setOpaque(false);
        row.setBorder(BorderFactory.createEmptyBorder(0, Theme.MARGIN, 0, Theme.MARGIN));
        memoryKeys.buttons().forEach(row::add);
        row.add(memoryListButton);
        row.setPreferredSize(new Dimension(0, Theme.MEMORY_ROW_HEIGHT));
        return row;
    }

    private JPanel createLowerArea() {
        JPanel keys = new JPanel(new GridLayout(KEYPAD_ROWS, KeySpecs.COLUMNS, Theme.KEY_GAP, Theme.KEY_GAP));
        keys.setName("keypad");
        keys.setOpaque(false);
        keypad.buttons().forEach(keys::add);

        lowerArea.setName("lowerArea");
        lowerArea.setOpaque(false);
        lowerArea.setBorder(BorderFactory.createEmptyBorder(Theme.KEY_GAP, Theme.MARGIN, Theme.MARGIN,
                Theme.MARGIN));
        lowerArea.add(keys, Overlay.NONE.name());
        lowerArea.add(historyOverlay, Overlay.HISTORY.name());
        lowerArea.add(memoryOverlay, Overlay.MEMORY.name());
        lowerArea.add(menuOverlay, Overlay.MENU.name());
        return lowerArea;
    }

    private void bindKeys() {
        InputMap inputMap = getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap actionMap = getActionMap();
        keypad.bindKeys(inputMap, actionMap);
        memoryKeys.bindKeys(inputMap, actionMap);
        bind(inputMap, actionMap, "escape", KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), this::escape);
        bind(inputMap, actionMap, "undo", ctrl(KeyEvent.VK_Z), controller::undo);
        bind(inputMap, actionMap, "redo", ctrl(KeyEvent.VK_Y), controller::redo);
        bind(inputMap, actionMap, "toggleHistory", ctrl(KeyEvent.VK_H), () -> toggleOverlay(Overlay.HISTORY));
    }

    private static void bind(InputMap inputMap, ActionMap actionMap, String name, KeyStroke stroke, Runnable task) {
        inputMap.put(stroke, name);
        actionMap.put(name, Actions.of(task));
    }

    private static KeyStroke ctrl(int keyCode) {
        return KeyStroke.getKeyStroke(keyCode, InputEvent.CTRL_DOWN_MASK);
    }

    private void escape() {
        if (overlay == Overlay.NONE) {
            controller.execute(BasicCommand.CLEAR);
        } else {
            showOverlay(Overlay.NONE);
        }
    }

    private void toggleOverlay(Overlay target) {
        showOverlay(overlay == target ? Overlay.NONE : target);
    }

    private void showOverlay(Overlay target) {
        overlay = target;
        cards.show(lowerArea, target.name());
    }

    private void select(Command command) {
        afterClosing(() -> controller.execute(command));
    }

    private void afterClosing(Runnable task) {
        showOverlay(Overlay.NONE);
        task.run();
    }
}
