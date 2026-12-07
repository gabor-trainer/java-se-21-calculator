package hu.training.calculator.ui;

import java.awt.event.ActionEvent;
import java.util.Objects;
import javax.swing.AbstractAction;
import javax.swing.Action;

/**
 * Adapts plain {@link Runnable}s to Swing {@link Action}s for key bindings.
 */
final class Actions {

    private Actions() {
    }

    /**
     * Creates an action.
     *
     * @param task what the action does
     * @return the action
     */
    static Action of(Runnable task) {
        Objects.requireNonNull(task, "task");
        return new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent event) {
                task.run();
            }
        };
    }
}
