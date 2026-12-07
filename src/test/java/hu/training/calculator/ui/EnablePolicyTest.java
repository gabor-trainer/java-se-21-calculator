package hu.training.calculator.ui;

import java.util.List;
import org.junit.jupiter.api.Test;

import static hu.training.calculator.ui.UiTestSupport.model;
import static org.assertj.core.api.Assertions.assertThat;

@OnEdt
class EnablePolicyTest {

    @Test
    void alwaysIsAlwaysEnabled() {
        assertThat(EnablePolicy.ALWAYS.isEnabled(model(true, List.of()))).isTrue();
    }

    @Test
    void noErrorIsDisabledByAnError() {
        assertThat(EnablePolicy.NO_ERROR.isEnabled(model(false, List.of()))).isTrue();
        assertThat(EnablePolicy.NO_ERROR.isEnabled(model(true, List.of()))).isFalse();
    }

    @Test
    void memoryNeedsAValueAndNoError() {
        assertThat(EnablePolicy.MEMORY.isEnabled(model(false, List.of("5")))).isTrue();
        assertThat(EnablePolicy.MEMORY.isEnabled(model(false, List.of()))).isFalse();
        assertThat(EnablePolicy.MEMORY.isEnabled(model(true, List.of("5")))).isFalse();
    }
}
