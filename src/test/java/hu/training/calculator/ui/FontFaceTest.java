package hu.training.calculator.ui;

import java.awt.Font;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

class FontFaceTest {

    private static final FontFace FIRST = new FontFace("First", Font.PLAIN);
    private static final FontFace SECOND = new FontFace("Second", Font.PLAIN);
    private static final FontFace FALLBACK = new FontFace(Font.SANS_SERIF, Font.BOLD);

    @Test
    void choosesTheFirstInstalledPreference() {
        assertThat(FontFace.choose(Set.of("Second", "First"), List.of(FIRST, SECOND), FALLBACK)).isEqualTo(FIRST);
        assertThat(FontFace.choose(Set.of("Second"), List.of(FIRST, SECOND), FALLBACK)).isEqualTo(SECOND);
    }

    @Test
    void fallsBackWhenNoPreferenceIsInstalled() {
        assertThat(FontFace.choose(Set.of("Other"), List.of(FIRST, SECOND), FALLBACK)).isEqualTo(FALLBACK);
    }

    @Test
    void createsFontsOfTheFace() {
        Font font = FALLBACK.font(13.5f);

        assertThat(font.getFamily()).isEqualTo(new Font(Font.SANS_SERIF, Font.BOLD, 12).getFamily());
        assertThat(font.isBold()).isTrue();
        assertThat(font.getSize2D()).isEqualTo(13.5f);
        assertThat(FALLBACK.family()).isEqualTo(Font.SANS_SERIF);
        assertThat(FALLBACK.style()).isEqualTo(Font.BOLD);
    }

    @Test
    void rejectsMissingFamily() {
        assertThatNullPointerException().isThrownBy(() -> new FontFace(null, Font.PLAIN));
    }
}
