package hu.training.calculator.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

class UndoRedoManagerTest {

    private final UndoRedoManager<String> manager = new UndoRedoManager<>(3);

    @Test
    void startsWithNothingToUndoOrRedo() {
        assertThat(manager.canUndo()).isFalse();
        assertThat(manager.canRedo()).isFalse();
        assertThat(manager.undo("current")).isEmpty();
        assertThat(manager.redo("current")).isEmpty();
    }

    @Test
    void undoReturnsTheRecordedStatesInReverseOrder() {
        manager.record("a");
        manager.record("b");

        assertThat(manager.undo("c")).contains("b");
        assertThat(manager.undo("b")).contains("a");
        assertThat(manager.canUndo()).isFalse();
    }

    @Test
    void redoReturnsTheUndoneStates() {
        manager.record("a");
        manager.record("b");
        manager.undo("c");
        manager.undo("b");

        assertThat(manager.canRedo()).isTrue();
        assertThat(manager.redo("a")).contains("b");
        assertThat(manager.redo("b")).contains("c");
        assertThat(manager.canRedo()).isFalse();
        assertThat(manager.undo("c")).contains("b");
    }

    @Test
    void recordingDiscardsRedoSteps() {
        manager.record("a");
        manager.undo("b");

        manager.record("a");

        assertThat(manager.canRedo()).isFalse();
    }

    @Test
    void dropsTheOldestStepBeyondCapacity() {
        manager.record("a");
        manager.record("b");
        manager.record("c");
        manager.record("d");

        assertThat(manager.undo("e")).contains("d");
        assertThat(manager.undo("d")).contains("c");
        assertThat(manager.undo("c")).contains("b");
        assertThat(manager.undo("b")).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    void rejectsNonPositiveCapacity(int capacity) {
        assertThatIllegalArgumentException().isThrownBy(() -> new UndoRedoManager<String>(capacity));
    }

    @Test
    void rejectsNullStates() {
        assertThatNullPointerException().isThrownBy(() -> manager.record(null));
        assertThatNullPointerException().isThrownBy(() -> manager.undo(null));
        assertThatNullPointerException().isThrownBy(() -> manager.redo(null));
    }
}
