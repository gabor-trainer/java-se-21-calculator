package hu.training.calculator.ui;

import java.awt.Font;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

@OnEdt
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
    void createsFontsOfItsFamilyStyleAndFractionalSize() {
        Font font = new FontFace(Font.DIALOG, Font.ITALIC).font(13.5f);

        assertThat(font.getFamily()).isEqualTo(new Font(Font.DIALOG, Font.PLAIN, 12).getFamily());
        assertThat(font.getStyle()).isEqualTo(Font.ITALIC);
        assertThat(font.getSize2D()).as("not rounded to whole points").isEqualTo(13.5f);
    }

    @Test
    void rejectsMissingFamily() {
        assertThatNullPointerException().isThrownBy(() -> new FontFace(null, Font.PLAIN));
    }
}
