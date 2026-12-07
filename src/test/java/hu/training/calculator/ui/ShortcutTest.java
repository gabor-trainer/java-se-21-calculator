package hu.training.calculator.ui;

import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import javax.swing.KeyStroke;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

@OnEdt
class ShortcutTest {

    @Test
    void typedShortcutsMatchTheCharacter() {
        Shortcut percent = Shortcut.typed('%');

        assertThat(percent.keyStroke()).isEqualTo(KeyStroke.getKeyStroke('%'));
        assertThat(percent.text()).isEqualTo("%");
    }

    @Test
    void keyShortcutsAreNamedAfterTheKey() {
        Shortcut delete = Shortcut.key(KeyEvent.VK_DELETE);

        assertThat(delete.keyStroke()).isEqualTo(KeyStroke.getKeyStroke(KeyEvent.VK_DELETE, 0));
        assertThat(delete.text()).isEqualTo(KeyEvent.getKeyText(KeyEvent.VK_DELETE));
    }

    @Test
    void ctrlShortcutsNameTheModifier() {
        Shortcut undo = Shortcut.ctrl(KeyEvent.VK_Z);

        assertThat(undo.keyStroke()).isEqualTo(KeyStroke.getKeyStroke(KeyEvent.VK_Z, InputEvent.CTRL_DOWN_MASK));
        assertThat(undo.text()).isEqualTo(InputEvent.getModifiersExText(InputEvent.CTRL_DOWN_MASK) + "+"
                + KeyEvent.getKeyText(KeyEvent.VK_Z));
    }

    @Test
    void describesAnAction() {
        assertThat(new Shortcut(KeyStroke.getKeyStroke('q'), "Q").describe("Square")).isEqualTo("Square (Q)");
    }

    @Test
    void requiresBothParts() {
        assertThatNullPointerException().isThrownBy(() -> new Shortcut(null, "x"));
        assertThatNullPointerException().isThrownBy(() -> new Shortcut(KeyStroke.getKeyStroke('x'), null));
    }

    @Test
    void panelShortcutsDescribeThemselves() {
        assertThat(PanelShortcut.UNDO.description()).isEqualTo("Undo");
        assertThat(PanelShortcut.UNDO.shortcut()).isEqualTo(Shortcut.ctrl(KeyEvent.VK_Z));
        assertThat(PanelShortcut.REDO.shortcut()).isEqualTo(Shortcut.ctrl(KeyEvent.VK_Y));
        assertThat(PanelShortcut.TOGGLE_HISTORY.toolTip())
                .isEqualTo("History (" + Shortcut.ctrl(KeyEvent.VK_H).text() + ")");
    }
}
