package hu.training.calculator.ui;

import javax.swing.LookAndFeel;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import javax.swing.plaf.metal.MetalLookAndFeel;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@OnEdt
class SystemLookAndFeelTest {

    private final LookAndFeel original = UIManager.getLookAndFeel();

    @AfterEach
    void restoreLookAndFeel() throws UnsupportedLookAndFeelException {
        UIManager.setLookAndFeel(original);
    }

    @Test
    void installsThePlatformLookAndFeel() {
        assertThat(SystemLookAndFeel.install()).isTrue();

        assertThat(UIManager.getLookAndFeel().getClass().getName())
                .isEqualTo(UIManager.getSystemLookAndFeelClassName());
    }

    @Test
    void installsAGivenLookAndFeel() {
        assertThat(SystemLookAndFeel.install(MetalLookAndFeel.class.getName())).isTrue();

        assertThat(UIManager.getLookAndFeel()).isInstanceOf(MetalLookAndFeel.class);
    }

    @Test
    void keepsTheCurrentLookAndFeelWhenOneCannotBeLoaded() {
        LookAndFeel before = UIManager.getLookAndFeel();

        assertThat(SystemLookAndFeel.install("no.such.LookAndFeel")).isFalse();
        assertThat(SystemLookAndFeel.install(String.class.getName())).isFalse();

        assertThat(UIManager.getLookAndFeel()).isSameAs(before);
    }
}
