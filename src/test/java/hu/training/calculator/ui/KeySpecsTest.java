package hu.training.calculator.ui;

import hu.training.calculator.command.BasicCommand;
import hu.training.calculator.command.BinaryOperationCommand;
import hu.training.calculator.command.DigitCommand;
import hu.training.calculator.core.BinaryOperation;

import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.swing.KeyStroke;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

class KeySpecsTest {

    private final List<KeySpec> keypad = KeySpecs.keypad(',');

    @Test
    void keypadHasSixRowsOfFourKeysInWindowsOrder() {
        assertThat(keypad).hasSize(6 * KeySpecs.COLUMNS);
        assertThat(keypad).extracting(KeySpec::name).containsExactly(
                "key.percent", "key.clearEntry", "key.clear", "key.backspace",
                "key.reciprocal", "key.square", "key.squareRoot", "key.divide",
                "key.7", "key.8", "key.9", "key.multiply",
                "key.4", "key.5", "key.6", "key.subtract",
                "key.1", "key.2", "key.3", "key.add",
                "key.negate", "key.0", "key.decimal", "key.equals");
    }

    @Test
    void keysCarryTheirCommandsAndLooks() {
        KeySpec seven = spec("key.7");
        assertThat(seven.command()).isEqualTo(new DigitCommand(7));
        assertThat(seven.text()).isEqualTo("7");
        assertThat(seven.style()).isEqualTo(ButtonStyle.DIGIT);
        assertThat(seven.policy()).isEqualTo(EnablePolicy.ALWAYS);
        assertThat(seven.toolTip()).isNull();

        KeySpec plus = spec("key.add");
        assertThat(plus.command()).isEqualTo(new BinaryOperationCommand(BinaryOperation.ADD));
        assertThat(plus.icon()).isInstanceOf(VectorIcon.class);
        assertThat(plus.policy()).isEqualTo(EnablePolicy.NO_ERROR);

        assertThat(spec("key.equals").style()).isEqualTo(ButtonStyle.ACCENT);
        assertThat(spec("key.square").icon()).isInstanceOf(FormulaIcon.class);
    }

    @Test
    void decimalKeyShowsTheSeparator() {
        assertThat(spec("key.decimal").text()).isEqualTo(",");
        assertThat(KeySpecs.keypad('.').get(22).text()).isEqualTo(".");
    }

    @Test
    void shortcutsAreUnique() {
        List<KeyStroke> strokes = new ArrayList<>();
        keypad.forEach(spec -> strokes.addAll(spec.keyStrokes()));
        KeySpecs.memory().forEach(spec -> strokes.addAll(spec.keyStrokes()));
        Set<KeyStroke> unique = new HashSet<>(strokes);

        assertThat(unique).hasSameSizeAs(strokes);
        assertThat(spec("key.equals").keyStrokes()).containsExactly(
                KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), KeyStroke.getKeyStroke('='));
    }

    @Test
    void memoryRowHasFiveCommandKeys() {
        List<KeySpec> memory = KeySpecs.memory();

        assertThat(memory).extracting(KeySpec::text).containsExactly("MC", "MR", "M+", "M−", "MS");
        assertThat(memory.get(0).command()).isEqualTo(BasicCommand.MEMORY_CLEAR);
        assertThat(memory.get(0).policy()).isEqualTo(EnablePolicy.MEMORY);
        assertThat(memory.get(4).keyStrokes())
                .containsExactly(KeyStroke.getKeyStroke(KeyEvent.VK_M, InputEvent.CTRL_DOWN_MASK));
    }

    @Test
    void specsRejectMissingParts() {
        assertThatNullPointerException().isThrownBy(() -> new KeySpec(null, "", null, BasicCommand.CLEAR,
                ButtonStyle.DIGIT, EnablePolicy.ALWAYS, null, List.of()));
        assertThatNullPointerException().isThrownBy(() -> new KeySpec("n", null, null, BasicCommand.CLEAR,
                ButtonStyle.DIGIT, EnablePolicy.ALWAYS, null, List.of()));
        assertThatNullPointerException().isThrownBy(() -> new KeySpec("n", "", null, null,
                ButtonStyle.DIGIT, EnablePolicy.ALWAYS, null, List.of()));
        assertThatNullPointerException().isThrownBy(() -> new KeySpec("n", "", null, BasicCommand.CLEAR,
                null, EnablePolicy.ALWAYS, null, List.of()));
        assertThatNullPointerException().isThrownBy(() -> new KeySpec("n", "", null, BasicCommand.CLEAR,
                ButtonStyle.DIGIT, null, null, List.of()));
    }

    private KeySpec spec(String name) {
        return keypad.stream().filter(spec -> spec.name().equals(name)).findFirst().orElseThrow();
    }
}
