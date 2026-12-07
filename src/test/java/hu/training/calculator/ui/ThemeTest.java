package hu.training.calculator.ui;

import java.awt.Font;
import java.util.Set;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@OnEdt
class ThemeTest {

    @Test
    void prefersSegoeUiVariableThenSegoeUi() {
        assertThat(Theme.regularFace(Set.of("Segoe UI", "Segoe UI Variable Text")).family())
                .isEqualTo("Segoe UI Variable Text");
        assertThat(Theme.regularFace(Set.of("Segoe UI"))).isEqualTo(new FontFace("Segoe UI", Font.PLAIN));
        assertThat(Theme.regularFace(Set.of())).isEqualTo(new FontFace(Font.SANS_SERIF, Font.PLAIN));
    }

    @Test
    void usesADedicatedSemiboldFamilyWhenInstalled() {
        FontFace regular = new FontFace("Segoe UI", Font.PLAIN);

        assertThat(Theme.semiboldFace(Set.of("Segoe UI", "Segoe UI Semibold"), regular))
                .isEqualTo(new FontFace("Segoe UI Semibold", Font.PLAIN));
    }

    @Test
    void emboldensTheRegularFamilyOtherwise() {
        FontFace regular = new FontFace(Font.SANS_SERIF, Font.PLAIN);

        assertThat(Theme.semiboldFace(Set.of(), regular)).isEqualTo(new FontFace(Font.SANS_SERIF, Font.BOLD));
    }

    @Test
    void providesFontsOfTheRequestedSize() {
        assertThat(Theme.regular(17).getSize2D()).isEqualTo(17f);
        assertThat(Theme.semibold(46).getSize2D()).isEqualTo(46f);
        assertThat(Theme.variable(19).isItalic()).isTrue();
        assertThat(Theme.keyFont().getSize2D()).isEqualTo(Theme.KEY_FONT_SIZE);
        assertThat(Theme.memoryFont().getSize2D()).isEqualTo(Theme.MEMORY_FONT_SIZE);
    }

    @Test
    void textColoursFollowTheButtonState() {
        assertThat(Theme.PRIMARY_TEXT.normal()).isEqualTo(Theme.TEXT);
        assertThat(Theme.SECONDARY_TEXT.normal()).isEqualTo(Theme.TEXT_SECONDARY);
        assertThat(Theme.SECONDARY_TEXT.disabled()).isEqualTo(Theme.TEXT_DISABLED);
        assertThat(Theme.ACCENT_TEXT.pressed()).isEqualTo(Theme.TEXT_ON_ACCENT_PRESSED);
    }
}
