package hu.training.calculator.ui;

import java.awt.Color;
import java.util.Objects;

/**
 * A colour for each {@link ButtonState}.
 *
 * @param normal   the colour at rest
 * @param hover    the colour under the mouse
 * @param pressed  the colour while pressed
 * @param disabled the colour when disabled
 */
record StateColors(Color normal, Color hover, Color pressed, Color disabled) {

    /**
     * Validates the colours.
     *
     * @param normal   the colour at rest
     * @param hover    the colour under the mouse
     * @param pressed  the colour while pressed
     * @param disabled the colour when disabled
     */
    StateColors {
        Objects.requireNonNull(normal, "normal");
        Objects.requireNonNull(hover, "hover");
        Objects.requireNonNull(pressed, "pressed");
        Objects.requireNonNull(disabled, "disabled");
    }

    /**
     * Returns the colour of a state.
     *
     * @param state the state
     * @return its colour
     */
    Color get(ButtonState state) {
        return state.select(this);
    }
}
