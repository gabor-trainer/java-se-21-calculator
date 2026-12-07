package hu.training.calculator.command;

import hu.training.calculator.core.Calculator;
import hu.training.calculator.core.CalculatorEngine;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BasicCommandTest {

    @Mock
    private Calculator calculator;

    @Mock
    private CalculatorEngine engine;

    private void stubEngine() {
        when(calculator.engine()).thenReturn(engine);
    }

    @Test
    void decimalPoint() {
        stubEngine();
        BasicCommand.DECIMAL_POINT.execute(calculator);
        verify(engine).inputDecimalPoint();
        verifyNoMoreInteractions(engine);
    }

    @Test
    void percent() {
        stubEngine();
        BasicCommand.PERCENT.execute(calculator);
        verify(engine).percent();
        verifyNoMoreInteractions(engine);
    }

    @Test
    void clear() {
        stubEngine();
        BasicCommand.CLEAR.execute(calculator);
        verify(engine).clear();
        verifyNoMoreInteractions(engine);
    }

    @Test
    void clearEntry() {
        stubEngine();
        BasicCommand.CLEAR_ENTRY.execute(calculator);
        verify(engine).clearEntry();
        verifyNoMoreInteractions(engine);
    }

    @Test
    void backspace() {
        stubEngine();
        BasicCommand.BACKSPACE.execute(calculator);
        verify(engine).backspace();
        verifyNoMoreInteractions(engine);
    }

    @Test
    void equals() {
        BasicCommand.EQUALS.execute(calculator);
        verify(calculator).evaluate();
        verifyNoMoreInteractions(calculator);
    }

    @Test
    void memoryStore() {
        BasicCommand.MEMORY_STORE.execute(calculator);
        verify(calculator).memoryStore();
        verifyNoMoreInteractions(calculator);
    }

    @Test
    void memoryRecall() {
        BasicCommand.MEMORY_RECALL.execute(calculator);
        verify(calculator).memoryRecall();
        verifyNoMoreInteractions(calculator);
    }

    @Test
    void memoryAdd() {
        BasicCommand.MEMORY_ADD.execute(calculator);
        verify(calculator).memoryAdd();
        verifyNoMoreInteractions(calculator);
    }

    @Test
    void memorySubtract() {
        BasicCommand.MEMORY_SUBTRACT.execute(calculator);
        verify(calculator).memorySubtract();
        verifyNoMoreInteractions(calculator);
    }

    @Test
    void memoryClear() {
        BasicCommand.MEMORY_CLEAR.execute(calculator);
        verify(calculator).memoryClear();
        verifyNoMoreInteractions(calculator);
    }

    @Test
    void historyClear() {
        BasicCommand.HISTORY_CLEAR.execute(calculator);
        verify(calculator).historyClear();
        verifyNoMoreInteractions(calculator);
    }
}
