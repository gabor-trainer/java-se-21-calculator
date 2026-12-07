package hu.training.calculator.ui;

import java.awt.Font;
import java.util.Collection;
import java.util.List;
import java.util.Objects;

/**
 * A font family together with the AWT style that gives the wanted weight, such as
 * {@code Segoe UI Semibold} with {@link Font#PLAIN}.
 *
 * @param family the font family name
 * @param style  the AWT style flags
 */
record FontFace(String family, int style) {

    /**
     * Validates the family.
     *
     * @param family the font family name
     * @param style  the AWT style flags
     */
    FontFace {
        Objects.requireNonNull(family, "family");
    }

    /**
     * Picks the first preferred face whose family is installed.
     *
     * @param available the installed family names
     * @param preferred the faces in order of preference
     * @param fallback  the face used when none of the preferred ones is installed
     * @return the chosen face
     */
    static FontFace choose(Collection<String> available, List<FontFace> preferred, FontFace fallback) {
        return preferred.stream()
                .filter(face -> available.contains(face.family()))
                .findFirst()
                .orElse(fallback);
    }

    /**
     * Creates a font of this face.
     *
     * @param size the size in points
     * @return the font
     */
    Font font(float size) {
        return new Font(family, style, 1).deriveFont(size);
    }
}
