package hu.training.calculator.ui;

import java.awt.Color;
import java.util.function.Function;
import javax.swing.ButtonModel;

/**
 * The visual states of a key, each selecting its colour from a {@link StateColors} set.
 */
enum ButtonState {

    /** At rest. */
    NORMAL(StateColors::normal),
    /** The mouse is over the key. */
    HOVER(StateColors::hover),
    /** The key is being pressed. */
    PRESSED(StateColors::pressed),
    /** The key cannot be used. */
    DISABLED(StateColors::disabled);

    private final Function<StateColors, Color> selector;

    ButtonState(Function<StateColors, Color> selector) {
        this.selector = selector;
    }

    /**
     * Determines the state shown for a button model.
     *
     * @param model the button model
     * @return the visual state
     */
    static ButtonState of(ButtonModel model) {
        if (!model.isEnabled()) {
            return DISABLED;
        }
        if (model.isPressed() && model.isArmed()) {
            return PRESSED;
        }
        return model.isRollover() ? HOVER : NORMAL;
    }

    /**
     * Selects the colour of this state.
     *
     * @param colors the colours of all states
     * @return the colour of this state
     */
    Color select(StateColors colors) {
        return selector.apply(colors);
    }
}
