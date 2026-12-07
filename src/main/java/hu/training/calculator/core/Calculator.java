package hu.training.calculator.core;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * The calculator model: a facade over the engine, the memory and the history, and the receiver
 * of every command. It is also the originator of the undo/redo mementos.
 */
public final class Calculator {

    private final CalculatorEngine engine;
    private final Memory memory = new Memory();
    private final History history = new History();

    /**
     * Creates a calculator showing zero, with empty memory and history.
     *
     * @param formatter formats numbers for the display
     */
    public Calculator(NumberFormatter formatter) {
        this.engine = new CalculatorEngine(formatter);
    }

    /**
     * Returns the arithmetic engine.
     *
     * @return the engine
     */
    public CalculatorEngine engine() {
        return engine;
    }

    /**
     * Presses equals and records a completed calculation in the history.
     */
    public void evaluate() {
        engine.evaluate().ifPresent(history::add);
    }

    /**
     * Stores the shown value in a new memory slot (MS).
     */
    public void memoryStore() {
        withShownValue(memory::store);
    }

    /**
     * Adds the shown value to the most recent memory slot (M+).
     */
    public void memoryAdd() {
        withShownValue(memory::add);
    }

    /**
     * Subtracts the shown value from the most recent memory slot (M−).
     */
    public void memorySubtract() {
        withShownValue(memory::subtract);
    }

    /**
     * Recalls the most recent memory value (MR); does nothing if memory is empty.
     */
    public void memoryRecall() {
        if (!memory.isEmpty()) {
            memoryRecall(0);
        }
    }

    /**
     * Recalls a memory value.
     *
     * @param index the position, 0 being the most recent
     */
    public void memoryRecall(int index) {
        if (!engine.isError()) {
            engine.recall(memory.get(index));
        }
    }

    /**
     * Clears the memory (MC).
     */
    public void memoryClear() {
        if (!engine.isError()) {
            memory.clear();
        }
    }

    /**
     * Recalls the result of a past calculation.
     *
     * @param index the position, 0 being the most recent
     */
    public void historyRecall(int index) {
        engine.recall(history.get(index).result());
    }

    /**
     * Clears the history.
     */
    public void historyClear() {
        history.clear();
    }

    /**
     * Returns the memory values, the most recent first.
     *
     * @return an unmodifiable copy
     */
    public List<BigDecimal> memoryValues() {
        return memory.values();
    }

    /**
     * Returns the history, the most recent first.
     *
     * @return an unmodifiable copy
     */
    public List<Calculation> calculations() {
        return history.calculations();
    }

    /**
     * Captures the full state.
     *
     * @return the memento
     */
    public CalculatorMemento save() {
        return new CalculatorMemento(engine.saveState(), memory.values(), history.calculations());
    }

    /**
     * Reinstates a captured state.
     *
     * @param memento the memento
     */
    public void restore(CalculatorMemento memento) {
        Objects.requireNonNull(memento, "memento");
        engine.restoreState(memento.engine());
        memory.restore(memento.memory());
        history.restore(memento.history());
    }

    private void withShownValue(Consumer<BigDecimal> action) {
        if (!engine.isError()) {
            action.accept(engine.currentValue());
            engine.commitEntry();
        }
    }
}
