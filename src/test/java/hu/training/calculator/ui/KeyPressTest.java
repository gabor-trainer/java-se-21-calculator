package hu.training.calculator.ui;

import java.awt.event.ActionEvent;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

@OnEdt
class KeyPressTest {

    private final AtomicInteger clicks = new AtomicInteger();
    private final KeyButton key = new KeyButton(ButtonStyle.DIGIT);
    private final KeyPress press = new KeyPress(key);

    KeyPressTest() {
        key.addActionListener(event -> clicks.incrementAndGet());
    }

    @Test
    void clicksAtOnceAndLooksPressedUntilReleased() {
        press.run();

        assertThat(clicks).hasValue(1);
        assertThat(key.state()).isEqualTo(ButtonState.PRESSED);
        assertThat(press.releaseTimer().isRunning()).isTrue();
        assertThat(press.releaseTimer().isRepeats()).isFalse();
        assertThat(press.releaseTimer().getInitialDelay()).isEqualTo(Theme.KEY_PRESS_FEEDBACK_MILLIS);

        fireReleaseTimer();

        assertThat(key.state()).isEqualTo(ButtonState.NORMAL);
        assertThat(clicks).as("releasing does not click again").hasValue(1);
    }

    @Test
    void repeatedPressesClickEachTime() {
        press.run();
        press.run();
        fireReleaseTimer();

        assertThat(clicks).hasValue(2);
        assertThat(key.state()).isEqualTo(ButtonState.NORMAL);
    }

    @Test
    void disabledKeysIgnoreThePress() {
        key.setEnabled(false);

        press.run();

        assertThat(clicks).hasValue(0);
        assertThat(key.getModel().isPressed()).isFalse();
    }

    @Test
    void requiresAButton() {
        assertThatNullPointerException().isThrownBy(() -> new KeyPress(null));
    }

    private void fireReleaseTimer() {
        press.releaseTimer().stop();
        for (var listener : press.releaseTimer().getActionListeners()) {
            listener.actionPerformed(new ActionEvent(press.releaseTimer(), ActionEvent.ACTION_PERFORMED, null));
        }
    }
}
