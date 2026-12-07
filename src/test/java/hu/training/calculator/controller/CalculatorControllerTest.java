package hu.training.calculator.controller;

import hu.training.calculator.command.BasicCommand;
import hu.training.calculator.command.BinaryOperationCommand;
import hu.training.calculator.command.DigitCommand;
import hu.training.calculator.core.BinaryOperation;
import hu.training.calculator.core.Calculator;
import hu.training.calculator.core.CalculatorMemento;
import hu.training.calculator.core.NumberFormatter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

class CalculatorControllerTest {

    private static final NumberFormatter FORMATTER = new NumberFormatter('.', ',');

    private CalculatorController controller;

    @BeforeEach
    void setUp() {
        controller = CalculatorController.create(FORMATTER);
    }

    private void calculateTwoPlusThree() {
        controller.execute(new DigitCommand(2));
        controller.execute(new BinaryOperationCommand(BinaryOperation.ADD));
        controller.execute(new DigitCommand(3));
        controller.execute(BasicCommand.EQUALS);
    }

    @Test
    void initialModelShowsZero() {
        assertThat(controller.model())
                .isEqualTo(new DisplayModel("0", "", false, List.of(), List.of(), false, false));
    }

    @Test
    void executeUpdatesTheModel() {
        calculateTwoPlusThree();

        DisplayModel model = controller.model();
        assertThat(model.display()).isEqualTo("5");
        assertThat(model.expression()).isEqualTo("2 + 3 =");
        assertThat(model.history()).containsExactly(new HistoryItem("2 + 3 =", "5"));
        assertThat(model.canUndo()).isTrue();
        assertThat(model.canRedo()).isFalse();
    }

    @Test
    void modelFormatsMemoryValues() {
        controller.execute(new DigitCommand(1));
        controller.execute(new DigitCommand(2));
        controller.execute(new DigitCommand(3));
        controller.execute(new DigitCommand(4));
        controller.execute(BasicCommand.MEMORY_STORE);

        assertThat(controller.model().memory()).containsExactly("1,234");
        assertThat(controller.model().memoryAvailable()).isTrue();
    }

    @Test
    void modelReportsErrors() {
        controller.execute(new DigitCommand(1));
        controller.execute(new BinaryOperationCommand(BinaryOperation.DIVIDE));
        controller.execute(new DigitCommand(0));
        controller.execute(BasicCommand.EQUALS);

        assertThat(controller.model().error()).isTrue();
        assertThat(controller.model().display()).isEqualTo("Cannot divide by zero");
    }

    @Test
    void commandsWithoutEffectAreNotUndoable() {
        controller.execute(BasicCommand.BACKSPACE);
        controller.execute(new DigitCommand(0));

        assertThat(controller.model().canUndo()).isFalse();
    }

    @Test
    void undoAndRedoStepThroughChanges() {
        calculateTwoPlusThree();

        controller.undo();
        assertThat(controller.model().display()).isEqualTo("3");
        assertThat(controller.model().history()).isEmpty();
        assertThat(controller.model().canRedo()).isTrue();

        controller.undo();
        controller.undo();
        controller.undo();
        assertThat(controller.model().display()).isEqualTo("0");
        assertThat(controller.model().canUndo()).isFalse();

        controller.redo();
        controller.redo();
        controller.redo();
        controller.redo();
        assertThat(controller.model().display()).isEqualTo("5");
        assertThat(controller.model().history()).hasSize(1);
        assertThat(controller.model().canRedo()).isFalse();
    }

    @Test
    void undoAndRedoWithoutStepsKeepTheState() {
        controller.execute(new DigitCommand(4));
        controller.redo();
        assertThat(controller.model().display()).isEqualTo("4");

        controller.undo();
        controller.undo();
        assertThat(controller.model().display()).isEqualTo("0");
    }

    @Test
    void newCommandAfterUndoDiscardsRedo() {
        controller.execute(new DigitCommand(4));
        controller.undo();

        controller.execute(new DigitCommand(5));

        assertThat(controller.model().canRedo()).isFalse();
        assertThat(controller.model().display()).isEqualTo("5");
    }

    @Test
    void listenersAreNotifiedOfEveryChange() {
        CalculatorListener listener = mock(CalculatorListener.class);
        controller.addListener(listener);

        controller.execute(new DigitCommand(8));
        controller.undo();
        controller.redo();

        ArgumentCaptor<DisplayModel> models = ArgumentCaptor.forClass(DisplayModel.class);
        verify(listener, times(3)).calculatorChanged(models.capture());
        assertThat(models.getAllValues()).extracting(DisplayModel::display).containsExactly("8", "0", "8");
    }

    @Test
    void removedListenersAreNoLongerNotified() {
        CalculatorListener listener = mock(CalculatorListener.class);
        controller.addListener(listener);
        controller.removeListener(listener);

        controller.execute(new DigitCommand(8));

        verifyNoInteractions(listener);
    }

    @Test
    void rejectsNulls() {
        Calculator calculator = new Calculator(FORMATTER);
        UndoRedoManager<CalculatorMemento> undoRedo = new UndoRedoManager<>(1);

        assertThatNullPointerException().isThrownBy(() -> new CalculatorController(null, FORMATTER, undoRedo));
        assertThatNullPointerException().isThrownBy(() -> new CalculatorController(calculator, null, undoRedo));
        assertThatNullPointerException().isThrownBy(() -> new CalculatorController(calculator, FORMATTER, null));
        assertThatNullPointerException().isThrownBy(() -> controller.execute(null));
        assertThatNullPointerException().isThrownBy(() -> controller.addListener(null));
    }
}
