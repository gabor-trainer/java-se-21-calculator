package hu.training.calculator;

import hu.training.calculator.controller.CalculatorController;
import hu.training.calculator.core.NumberFormatter;
import hu.training.calculator.ui.AppIcon;
import hu.training.calculator.ui.CalculatorPanel;

import java.util.Locale;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;

/**
 * Starts the calculator: wires the model, the controller and the view into a window. Kept
 * free of logic because a window cannot be created in the headless test environment.
 */
public final class CalculatorApplication {

    private CalculatorApplication() {
    }

    /**
     * Opens the calculator window.
     *
     * @param args ignored
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(CalculatorApplication::open);
    }

    private static void open() {
        NumberFormatter formatter = NumberFormatter.forLocale(Locale.forLanguageTag("hu-HU"));
        CalculatorController controller = CalculatorController.create(formatter);
        JFrame frame = new JFrame("Calculator");
        frame.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        frame.setIconImages(AppIcon.images());
        frame.setContentPane(new CalculatorPanel(controller, formatter.decimalSeparator(), frame::setAlwaysOnTop));
        frame.pack();
        frame.setMinimumSize(frame.getSize());
        frame.setLocationByPlatform(true);
        frame.setVisible(true);
    }
}
