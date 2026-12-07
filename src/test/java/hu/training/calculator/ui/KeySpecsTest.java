package hu.training.calculator.ui;

import hu.training.calculator.command.BasicCommand;
import hu.training.calculator.command.BinaryOperationCommand;
import hu.training.calculator.command.DigitCommand;
import hu.training.calculator.core.BinaryOperation;

import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.swing.KeyStroke;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

@OnEdt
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
        KeySpec seven = spec(keypad, "key.7");
        assertThat(seven.command()).isEqualTo(new DigitCommand(7));
        assertThat(seven.text()).isEqualTo("7");
        assertThat(seven.style()).isEqualTo(ButtonStyle.DIGIT);
        assertThat(seven.policy()).isEqualTo(EnablePolicy.ALWAYS);

        KeySpec plus = spec(keypad, "key.add");
        assertThat(plus.command()).isEqualTo(new BinaryOperationCommand(BinaryOperation.ADD));
        assertThat(plus.icon()).isInstanceOf(VectorIcon.class);
        assertThat(plus.policy()).isEqualTo(EnablePolicy.NO_ERROR);

        assertThat(spec(keypad, "key.equals").style()).isEqualTo(ButtonStyle.ACCENT);
        assertThat(spec(keypad, "key.square").icon()).isInstanceOf(FormulaIcon.class);
    }

    @Test
    void toolTipsAreGeneratedFromTheFirstShortcut() {
        assertThat(spec(keypad, "key.clearEntry").toolTip())
                .isEqualTo("Clear entry (" + KeyEvent.getKeyText(KeyEvent.VK_DELETE) + ")");
        assertThat(spec(keypad, "key.reciprocal").toolTip()).isEqualTo("Reciprocal (R)");
        assertThat(spec(keypad, "key.7").toolTip()).as("digits explain themselves").isNull();
    }

    @Test
    void iconKeysHaveAnAccessibleName() {
        assertThat(spec(keypad, "key.backspace").accessibleName()).isEqualTo("Backspace");
        assertThat(spec(keypad, "key.divide").accessibleName()).isEqualTo("Divide by");
        assertThat(spec(keypad, "key.7").accessibleName()).as("falls back to the label").isEqualTo("7");
        for (KeySpec spec : keypad) {
            assertThat(spec.accessibleName()).as(spec.name()).isNotBlank();
        }
    }

    @Test
    void decimalKeyShowsAndPrefersTheSeparator() {
        KeySpec comma = spec(keypad, "key.decimal");
        assertThat(comma.text()).isEqualTo(",");
        assertThat(comma.shortcuts()).containsExactly(Shortcut.typed(','), Shortcut.typed('.'));

        KeySpec point = spec(KeySpecs.keypad('.'), "key.decimal");
        assertThat(point.text()).isEqualTo(".");
        assertThat(point.shortcuts()).containsExactly(Shortcut.typed('.'), Shortcut.typed(','));
    }

    @Test
    void shortcutsAreUnique() {
        List<KeyStroke> strokes = new ArrayList<>();
        keypad.forEach(spec -> spec.shortcuts().forEach(shortcut -> strokes.add(shortcut.keyStroke())));
        KeySpecs.memory().forEach(spec -> spec.shortcuts().forEach(shortcut -> strokes.add(shortcut.keyStroke())));
        for (PanelShortcut shortcut : PanelShortcut.values()) {
            strokes.add(shortcut.shortcut().keyStroke());
        }
        Set<KeyStroke> unique = new HashSet<>(strokes);

        assertThat(unique).hasSameSizeAs(strokes);
        assertThat(spec(keypad, "key.equals").shortcuts())
                .containsExactly(Shortcut.key(KeyEvent.VK_ENTER), Shortcut.typed('='));
        assertThat(spec(keypad, "key.clear").shortcuts()).containsExactly(Shortcut.key(KeyEvent.VK_ESCAPE));
    }

    @Test
    void memoryRowHasFiveCommandKeys() {
        List<KeySpec> memory = KeySpecs.memory();

        assertThat(memory).extracting(KeySpec::text).containsExactly("MC", "MR", "M+", "M−", "MS");
        KeySpec clear = spec(memory, "memory.clear");
        assertThat(clear.command()).isEqualTo(BasicCommand.MEMORY_CLEAR);
        assertThat(clear.policy()).isEqualTo(EnablePolicy.MEMORY);
        assertThat(spec(memory, "memory.store").shortcuts()).containsExactly(Shortcut.ctrl(KeyEvent.VK_M));
    }

    @Test
    void specWithoutShortcutsUsesTheDescriptionAsToolTip() {
        KeySpec spec = new KeySpec("n", "", null, BasicCommand.CLEAR, ButtonStyle.DIGIT, EnablePolicy.ALWAYS,
                "Clear", List.of());

        assertThat(spec.toolTip()).isEqualTo("Clear");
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

    static KeySpec spec(List<KeySpec> specs, String name) {
        return specs.stream().filter(spec -> spec.name().equals(name)).findFirst().orElseThrow();
    }
}
