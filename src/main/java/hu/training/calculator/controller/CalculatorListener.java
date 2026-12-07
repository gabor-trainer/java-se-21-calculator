package hu.training.calculator.controller;

/**
 * Observes the calculator: notified with a fresh view model after every change.
 */
@FunctionalInterface
public interface CalculatorListener {

    /**
     * Called after the calculator has changed.
     *
     * @param model what the view should now show
     */
    void calculatorChanged(DisplayModel model);
}
