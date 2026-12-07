package hu.training.calculator.controller;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Objects;
import java.util.Optional;

/**
 * Keeps the undo and redo stacks of mementos: the caretaker of the Memento pattern. It never
 * looks inside the mementos it holds.
 *
 * @param <T> the memento type
 */
public final class UndoRedoManager<T> {

    private final int capacity;
    private final Deque<T> undoStack = new ArrayDeque<>();
    private final Deque<T> redoStack = new ArrayDeque<>();

    /**
     * Creates a manager that keeps at most {@code capacity} undo steps, dropping the oldest.
     *
     * @param capacity the maximum number of undo steps
     * @throws IllegalArgumentException if the capacity is not positive
     */
    public UndoRedoManager(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Capacity must be positive: " + capacity);
        }
        this.capacity = capacity;
    }

    /**
     * Records the state before a change. Any redo steps are discarded.
     *
     * @param before the state before the change
     */
    public void record(T before) {
        undoStack.push(Objects.requireNonNull(before, "before"));
        if (undoStack.size() > capacity) {
            undoStack.removeLast();
        }
        redoStack.clear();
    }

    /**
     * Steps back.
     *
     * @param current the current state, kept for redo
     * @return the state to restore, or empty if there is nothing to undo
     */
    public Optional<T> undo(T current) {
        return step(undoStack, redoStack, current);
    }

    /**
     * Steps forward again after an undo.
     *
     * @param current the current state, kept for undo
     * @return the state to restore, or empty if there is nothing to redo
     */
    public Optional<T> redo(T current) {
        return step(redoStack, undoStack, current);
    }

    /**
     * Tells whether there is a step to undo.
     *
     * @return {@code true} if undo is possible
     */
    public boolean canUndo() {
        return !undoStack.isEmpty();
    }

    /**
     * Tells whether there is a step to redo.
     *
     * @return {@code true} if redo is possible
     */
    public boolean canRedo() {
        return !redoStack.isEmpty();
    }

    private static <T> Optional<T> step(Deque<T> from, Deque<T> to, T current) {
        Objects.requireNonNull(current, "current");
        if (from.isEmpty()) {
            return Optional.empty();
        }
        to.push(current);
        return Optional.of(from.pop());
    }
}
