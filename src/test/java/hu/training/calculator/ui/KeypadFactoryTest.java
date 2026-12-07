package hu.training.calculator.ui;

import hu.training.calculator.command.BasicCommand;
import hu.training.calculator.command.Command;
import hu.training.calculator.command.DigitCommand;

import java.awt.Font;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.ActionMap;
import javax.swing.InputMap;
import javax.swing.KeyStroke;
import org.junit.jupiter.api.Test;

import static hu.training.calculator.ui.UiTestSupport.model;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

@OnEdt
class KeypadFactoryTest {

    private static final Font FONT = Theme.keyFont();

    private final List<Command> executed = new ArrayList<>();
    private final KeypadFactory factory = new KeypadFactory(executed::add);

    @Test
    void buildsAKeyFromItsSpec() {
        KeySpec spec = new KeySpec("key.5", "5", null, new DigitCommand(5), ButtonStyle.DIGIT,
                EnablePolicy.ALWAYS, "Five", List.of(Shortcut.typed('5')));

        KeyButton key = factory.create(spec, FONT);

        assertThat(key.getName()).isEqualTo("key.5");
        assertThat(key.getText()).isEqualTo("5");
        assertThat(key.getIcon()).isNull();
        assertThat(key.getFont()).isEqualTo(FONT);
        assertThat(key.getToolTipText()).isEqualTo("Five (5)");
        assertThat(key.getAccessibleContext().getAccessibleName()).isEqualTo("Five");
        assertThat(key.style()).isEqualTo(ButtonStyle.DIGIT);
    }

    @Test
    void clickingAKeyExecutesItsCommand() {
        KeyGroup group = factory.createGroup(KeySpecs.keypad(','), FONT);

        button(group, "key.7").doClick(0);

        assertThat(executed).containsExactly(new DigitCommand(7));
    }

    @Test
    void groupEnablesKeysByPolicy() {
        KeyGroup group = factory.createGroup(KeySpecs.memory(), FONT);

        group.update(model(false, List.of()));
        assertThat(button(group, "memory.clear").isEnabled()).isFalse();
        assertThat(button(group, "memory.recall").isEnabled()).isFalse();
        assertThat(button(group, "memory.store").isEnabled()).isTrue();

        group.update(model(false, List.of("1")));
        assertThat(group.buttons()).extracting(KeyButton::isEnabled).containsOnly(true);

        group.update(model(true, List.of("1")));
        assertThat(group.buttons()).extracting(KeyButton::isEnabled).containsOnly(false);
    }

    @Test
    void shortcutsPressTheirKeysOnlyWhileEnabled() {
        KeyGroup group = factory.createGroup(KeySpecs.keypad(','), FONT);
        InputMap inputMap = new InputMap();
        ActionMap actionMap = new ActionMap();
        group.bindKeys(inputMap, actionMap);

        Object deleteAction = inputMap.get(KeyStroke.getKeyStroke(KeyEvent.VK_DELETE, 0));
        assertThat(deleteAction).isEqualTo("key.clearEntry");
        actionMap.get(deleteAction).actionPerformed(null);
        assertThat(executed).containsExactly(BasicCommand.CLEAR_ENTRY);
        assertThat(button(group, "key.clearEntry").state()).as("shows the press").isEqualTo(ButtonState.PRESSED);

        group.update(model(true, List.of()));
        actionMap.get(inputMap.get(KeyStroke.getKeyStroke('%'))).actionPerformed(null);
        assertThat(executed).containsExactly(BasicCommand.CLEAR_ENTRY);
        assertThat(button(group, "key.percent").state()).isEqualTo(ButtonState.DISABLED);
    }

    @Test
    void rejectsMissingParts() {
        assertThatNullPointerException().isThrownBy(() -> new KeypadFactory(null));
        assertThatNullPointerException().isThrownBy(() -> new KeyGroup.Key(null, new KeyButton(ButtonStyle.FLAT)));
        KeySpec spec = KeySpecsTest.spec(KeySpecs.memory(), "memory.clear");
        assertThatNullPointerException().isThrownBy(() -> new KeyGroup.Key(spec, null));
    }

    private static KeyButton button(KeyGroup group, String name) {
        return group.buttons().stream().filter(button -> name.equals(button.getName())).findFirst().orElseThrow();
    }
}
