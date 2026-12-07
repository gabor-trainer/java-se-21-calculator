package hu.training.calculator.ui;

import java.util.Objects;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;

/**
 * A calculator key: a button painted in one of the {@link ButtonStyle}s independently of the
 * installed look and feel. Its foreground follows the visual state, so text and the vector
 * icons, which paint in the foreground colour, are greyed when it is disabled.
 *
 * <p>Keys are not focusable: the keyboard is handled by key bindings on the window, so clicking
 * a key never moves the focus.
 */
class KeyButton extends JButton {

    private final ButtonStyle style;

    /**
     * Creates a key.
     *
     * @param style the look
     */
    KeyButton(ButtonStyle style) {
        this.style = Objects.requireNonNull(style, "style");
        setOpaque(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setFocusable(false);
        setRolloverEnabled(true);
        setBorder(BorderFactory.createEmptyBorder());
        setFont(Theme.regular(Theme.KEY_FONT_SIZE));
        addChangeListener(event -> updateForeground());
        updateForeground();
    }

    /**
     * Returns the look of the key.
     *
     * @return the style
     */
    ButtonStyle style() {
        return style;
    }

    /**
     * Returns the visual state the key is in.
     *
     * @return the state
     */
    ButtonState state() {
        return ButtonState.of(getModel());
    }

    /**
     * Makes a child component, such as a label inside a list entry, take its foreground from
     * the given colours whenever the state of this key changes.
     *
     * @param child  the child component
     * @param colors the child's text colour of each state
     */
    void followState(JComponent child, StateColors colors) {
        addChangeListener(event -> child.setForeground(colors.get(state())));
        child.setForeground(colors.get(state()));
    }

    /**
     * Installs the custom painting, whatever the look and feel.
     */
    @Override
    public void updateUI() {
        setUI(new KeyButtonUI());
    }

    private void updateForeground() {
        setForeground(style.foreground().get(state()));
    }
}
