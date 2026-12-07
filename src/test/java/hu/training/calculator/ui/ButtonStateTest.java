package hu.training.calculator.ui;

import java.awt.Color;
import javax.swing.DefaultButtonModel;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

@OnEdt
class ButtonStateTest {

    private final DefaultButtonModel model = new DefaultButtonModel();

    @Test
    void restingModelIsNormal() {
        assertThat(ButtonState.of(model)).isEqualTo(ButtonState.NORMAL);
    }

    @Test
    void rolloverIsHover() {
        model.setRollover(true);

        assertThat(ButtonState.of(model)).isEqualTo(ButtonState.HOVER);
    }

    @Test
    void pressedAndArmedIsPressed() {
        model.setRollover(true);
        model.setArmed(true);
        model.setPressed(true);

        assertThat(ButtonState.of(model)).isEqualTo(ButtonState.PRESSED);
    }

    @Test
    void pressedButNotArmedIsNotPressed() {
        model.setPressed(true);

        assertThat(ButtonState.of(model)).isEqualTo(ButtonState.NORMAL);
    }

    @Test
    void disabledWinsOverEverything() {
        model.setRollover(true);
        model.setEnabled(false);

        assertThat(ButtonState.of(model)).isEqualTo(ButtonState.DISABLED);
    }

    @Test
    void eachStateSelectsItsColour() {
        StateColors colors = new StateColors(Color.RED, Color.GREEN, Color.BLUE, Color.GRAY);

        assertThat(colors.get(ButtonState.NORMAL)).isEqualTo(Color.RED);
        assertThat(colors.get(ButtonState.HOVER)).isEqualTo(Color.GREEN);
        assertThat(colors.get(ButtonState.PRESSED)).isEqualTo(Color.BLUE);
        assertThat(colors.get(ButtonState.DISABLED)).isEqualTo(Color.GRAY);
    }

    @Test
    void stateColorsRequireEveryColour() {
        assertThatNullPointerException().isThrownBy(() -> new StateColors(null, Color.RED, Color.RED, Color.RED));
        assertThatNullPointerException().isThrownBy(() -> new StateColors(Color.RED, null, Color.RED, Color.RED));
        assertThatNullPointerException().isThrownBy(() -> new StateColors(Color.RED, Color.RED, null, Color.RED));
        assertThatNullPointerException().isThrownBy(() -> new StateColors(Color.RED, Color.RED, Color.RED, null));
    }
}
