package hu.training.calculator.controller;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

class DisplayModelTest {

    @Test
    void memoryIsAvailableWhenItHoldsValues() {
        assertThat(model(List.of("1")).memoryAvailable()).isTrue();
        assertThat(model(List.of()).memoryAvailable()).isFalse();
    }

    @Test
    void copiesItsLists() {
        List<String> memory = new ArrayList<>(List.of("1"));
        List<HistoryItem> history = new ArrayList<>(List.of(new HistoryItem("1 + 1 =", "2")));

        DisplayModel model = new DisplayModel("0", "", false, memory, history, false, false);
        memory.clear();
        history.clear();

        assertThat(model.memory()).containsExactly("1");
        assertThat(model.history()).containsExactly(new HistoryItem("1 + 1 =", "2"));
    }

    @Test
    void requiresAllComponents() {
        List<String> memory = List.of();
        List<HistoryItem> history = List.of();

        assertThatNullPointerException().isThrownBy(() -> new DisplayModel(null, "", false, memory, history, false, false));
        assertThatNullPointerException().isThrownBy(() -> new DisplayModel("0", null, false, memory, history, false, false));
        assertThatNullPointerException().isThrownBy(() -> new DisplayModel("0", "", false, null, history, false, false));
        assertThatNullPointerException().isThrownBy(() -> new DisplayModel("0", "", false, memory, null, false, false));
    }

    @Test
    void historyItemRequiresBothComponents() {
        assertThatNullPointerException().isThrownBy(() -> new HistoryItem(null, "2"));
        assertThatNullPointerException().isThrownBy(() -> new HistoryItem("1 + 1 =", null));
    }

    private static DisplayModel model(List<String> memory) {
        return new DisplayModel("0", "", false, memory, List.of(), false, false);
    }
}
