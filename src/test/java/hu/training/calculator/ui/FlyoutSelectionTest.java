package hu.training.calculator.ui;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

@OnEdt
class FlyoutSelectionTest {

    private final List<String> clicked = new ArrayList<>();
    private final KeyButton first = item("a");
    private final KeyButton second = item("b");
    private final KeyButton third = item("c");
    private final List<KeyButton> items = List.of(first, second, third);
    private final FlyoutSelection selection = new FlyoutSelection(() -> items);

    @Test
    void startsWithNothingSelected() {
        assertThat(selection.selected()).isNull();

        selection.pick();

        assertThat(clicked).isEmpty();
    }

    @Test
    void downSelectsFromTheTopAndShowsTheHoverLook() {
        selection.move(1);
        assertThat(selection.selected()).isSameAs(first);
        assertThat(first.state()).isEqualTo(ButtonState.HOVER);

        selection.move(1);
        assertThat(selection.selected()).isSameAs(second);
        assertThat(first.state()).isEqualTo(ButtonState.NORMAL);
    }

    @Test
    void staysAtTheEnds() {
        selection.move(-1);
        assertThat(selection.selected()).as("up from nothing").isNull();

        selection.move(1);
        selection.move(-1);
        assertThat(selection.selected()).isSameAs(first);

        selection.move(1);
        selection.move(1);
        selection.move(1);
        assertThat(selection.selected()).isSameAs(third);
    }

    @Test
    void skipsDisabledItems() {
        second.setEnabled(false);

        selection.move(1);
        selection.move(1);
        assertThat(selection.selected()).isSameAs(third);

        selection.move(-1);
        assertThat(selection.selected()).isSameAs(first);
    }

    @Test
    void enterPicksTheSelectedItem() {
        selection.move(1);
        selection.move(1);

        selection.pick();

        assertThat(clicked).containsExactly("b");
    }

    @Test
    void resetClearsTheSelection() {
        selection.move(1);

        selection.reset();

        assertThat(selection.selected()).isNull();
        assertThat(first.state()).isEqualTo(ButtonState.NORMAL);
    }

    @Test
    void requiresItems() {
        assertThatNullPointerException().isThrownBy(() -> new FlyoutSelection(null));
    }

    private KeyButton item(String name) {
        KeyButton button = new KeyButton(ButtonStyle.FLAT);
        button.setName(name);
        button.addActionListener(event -> clicked.add(name));
        return button;
    }
}
