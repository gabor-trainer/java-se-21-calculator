package hu.training.calculator.ui;

import java.util.Objects;
import javax.swing.AbstractButton;
import javax.swing.ButtonModel;
import javax.swing.Timer;

/**
 * Presses a key from the keyboard: clicks it at once, then keeps it looking pressed for a
 * moment, as the Windows calculator does, so the user sees which key the shortcut hit.
 *
 * <p>A disabled key ignores the press, so shortcuts of keys disabled by an error do nothing.
 */
final class KeyPress implements Runnable {

    private final AbstractButton button;
    private final Timer releaseTimer;

    /**
     * Creates the press action of a key.
     *
     * @param button the key
     */
    KeyPress(AbstractButton button) {
        this.button = Objects.requireNonNull(button, "button");
        this.releaseTimer = new Timer(Theme.KEY_PRESS_FEEDBACK_MILLIS, event -> release());
        releaseTimer.setRepeats(false);
    }

    /**
     * Clicks the key and shows it pressed until the release timer fires.
     */
    @Override
    public void run() {
        button.doClick(0);
        ButtonModel model = button.getModel();
        model.setArmed(true);
        model.setPressed(true);
        releaseTimer.restart();
    }

    /**
     * Returns the timer that ends the pressed look.
     *
     * @return the release timer
     */
    Timer releaseTimer() {
        return releaseTimer;
    }

    private void release() {
        ButtonModel model = button.getModel();
        // Disarm first: releasing an armed model would click the key a second time.
        model.setArmed(false);
        model.setPressed(false);
    }
}
