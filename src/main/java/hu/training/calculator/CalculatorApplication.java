package hu.training.calculator;

import hu.training.calculator.core.NumberFormatter;
import hu.training.calculator.ui.AppIcon;
import hu.training.calculator.ui.CalculatorPanel;
import hu.training.calculator.ui.SystemLookAndFeel;

import java.util.Locale;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;

/**
 * Starts the calculator: puts the view into a window. Kept to pure frame wiring, because a
 * window cannot be created in the headless test environment; everything else lives in tested
 * code.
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
        SystemLookAndFeel.install();
        NumberFormatter formatter = NumberFormatter.forLocale(Locale.getDefault(Locale.Category.FORMAT));
        JFrame frame = new JFrame(CalculatorPanel.TITLE);
        frame.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        frame.setIconImages(AppIcon.images());
        frame.setContentPane(CalculatorPanel.create(formatter, frame.isAlwaysOnTopSupported(),
                frame::setAlwaysOnTop));
        frame.pack();
        frame.setMinimumSize(frame.getSize());
        frame.setLocationByPlatform(true);
        frame.setVisible(true);
    }
}
