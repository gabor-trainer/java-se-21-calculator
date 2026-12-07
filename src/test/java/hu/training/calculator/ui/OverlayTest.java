package hu.training.calculator.ui;

import java.util.List;
import org.junit.jupiter.api.Test;

import static hu.training.calculator.ui.UiTestSupport.model;
import static org.assertj.core.api.Assertions.assertThat;

@OnEdt
class OverlayTest {

    @Test
    void memoryFlyoutNeedsAStoredValueAndNoError() {
        assertThat(Overlay.MEMORY.isAvailable(model(false, List.of("5")))).isTrue();
        assertThat(Overlay.MEMORY.isAvailable(model(false, List.of()))).isFalse();
        assertThat(Overlay.MEMORY.isAvailable(model(true, List.of("5")))).isFalse();
    }

    @Test
    void otherFlyoutsAreAlwaysAvailable() {
        for (Overlay overlay : List.of(Overlay.NONE, Overlay.HISTORY, Overlay.MENU)) {
            assertThat(overlay.isAvailable(model(true, List.of()))).as(overlay.name()).isTrue();
        }
    }
}
