package hu.training.calculator.command;

import hu.training.calculator.core.Calculator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.function.Consumer;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

class BasicCommandTest {

    static Stream<Arguments> delegations() {
        return Stream.of(
                Arguments.of(BasicCommand.DECIMAL_POINT, (Consumer<Calculator>) Calculator::inputDecimalPoint),
                Arguments.of(BasicCommand.PERCENT, (Consumer<Calculator>) Calculator::percent),
                Arguments.of(BasicCommand.EQUALS, (Consumer<Calculator>) Calculator::evaluate),
                Arguments.of(BasicCommand.CLEAR, (Consumer<Calculator>) Calculator::clear),
                Arguments.of(BasicCommand.CLEAR_ENTRY, (Consumer<Calculator>) Calculator::clearEntry),
                Arguments.of(BasicCommand.BACKSPACE, (Consumer<Calculator>) Calculator::backspace),
                Arguments.of(BasicCommand.MEMORY_STORE, (Consumer<Calculator>) Calculator::memoryStore),
                Arguments.of(BasicCommand.MEMORY_RECALL, (Consumer<Calculator>) Calculator::memoryRecall),
                Arguments.of(BasicCommand.MEMORY_ADD, (Consumer<Calculator>) Calculator::memoryAdd),
                Arguments.of(BasicCommand.MEMORY_SUBTRACT, (Consumer<Calculator>) Calculator::memorySubtract),
                Arguments.of(BasicCommand.MEMORY_CLEAR, (Consumer<Calculator>) Calculator::memoryClear),
                Arguments.of(BasicCommand.HISTORY_CLEAR, (Consumer<Calculator>) Calculator::historyClear));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("delegations")
    void delegatesToTheCalculator(BasicCommand command, Consumer<Calculator> expectedCall) {
        Calculator calculator = mock(Calculator.class);

        command.execute(calculator);

        expectedCall.accept(verify(calculator));
        verifyNoMoreInteractions(calculator);
    }

    @Test
    void everyCommandIsTested() {
        assertThat(delegations().map(arguments -> arguments.get()[0]))
                .containsExactlyInAnyOrder((Object[]) BasicCommand.values());
    }
}
