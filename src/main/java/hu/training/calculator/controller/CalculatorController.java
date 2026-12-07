package hu.training.calculator.controller;

import hu.training.calculator.command.Command;
import hu.training.calculator.core.Calculator;
import hu.training.calculator.core.CalculatorMemento;
import hu.training.calculator.core.NumberFormatter;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * The controller of the MVC design: executes commands on the model, records undo steps and
 * notifies the observing views.
 *
 * <p>A memento is taken before each command; it becomes an undo step only if the command
 * actually changed something, so key presses that have no effect do not clutter the undo stack.
 *
 * <p><b>Threading:</b> the controller is not thread-safe. It must be used from a single thread;
 * in the Swing application that is the event dispatch thread. Listeners are notified
 * synchronously, on the thread that called {@link #execute}, {@link #undo} or {@link #redo}.
 */
public final class CalculatorController {

    /** The number of undo steps kept. */
    public static final int UNDO_CAPACITY = 100;

    private final Calculator calculator;
    private final UndoRedoManager<CalculatorMemento> undoRedo;
    private final List<CalculatorListener> listeners = new CopyOnWriteArrayList<>();

    /**
     * Creates a controller.
     *
     * @param calculator the model
     * @param undoRedo   keeps the undo and redo steps
     */
    public CalculatorController(Calculator calculator, UndoRedoManager<CalculatorMemento> undoRedo) {
        this.calculator = Objects.requireNonNull(calculator, "calculator");
        this.undoRedo = Objects.requireNonNull(undoRedo, "undoRedo");
    }

    /**
     * Creates a controller with a fresh model and the default undo capacity.
     *
     * @param formatter formats numbers for the display
     * @return the controller
     */
    public static CalculatorController create(NumberFormatter formatter) {
        return new CalculatorController(new Calculator(formatter), new UndoRedoManager<>(UNDO_CAPACITY));
    }

    /**
     * Executes a command and notifies the listeners.
     *
     * @param command the command
     */
    public void execute(Command command) {
        Objects.requireNonNull(command, "command");
        CalculatorMemento before = calculator.save();
        command.execute(calculator);
        if (!before.equals(calculator.save())) {
            undoRedo.record(before);
        }
        fireChanged();
    }

    /**
     * Undoes the last change, if any, and notifies the listeners.
     */
    public void undo() {
        apply(undoRedo.undo(calculator.save()));
    }

    /**
     * Redoes the last undone change, if any, and notifies the listeners.
     */
    public void redo() {
        apply(undoRedo.redo(calculator.save()));
    }

    /**
     * Registers a listener.
     *
     * @param listener the listener
     */
    public void addListener(CalculatorListener listener) {
        listeners.add(Objects.requireNonNull(listener, "listener"));
    }

    /**
     * Unregisters a listener.
     *
     * @param listener the listener
     */
    public void removeListener(CalculatorListener listener) {
        listeners.remove(listener);
    }

    /**
     * Builds the view model of the current state.
     *
     * @return the view model
     */
    public DisplayModel model() {
        NumberFormatter formatter = calculator.formatter();
        return new DisplayModel(
                calculator.displayText(),
                calculator.expressionText(),
                calculator.isError(),
                calculator.memoryValues().stream().map(formatter::format).toList(),
                calculator.calculations().stream()
                        .map(calculation -> new HistoryItem(calculation.expression(), formatter.format(calculation.result())))
                        .toList(),
                undoRedo.canUndo(),
                undoRedo.canRedo());
    }

    private void apply(Optional<CalculatorMemento> memento) {
        memento.ifPresent(calculator::restore);
        fireChanged();
    }

    private void fireChanged() {
        DisplayModel model = model();
        listeners.forEach(listener -> listener.calculatorChanged(model));
    }
}
