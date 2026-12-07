package hu.training.calculator.ui;

import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;

/**
 * Installs the platform look and feel, so tool tips, scroll bars and the other standard
 * components the calculator does not paint itself look native. The keys, icons and flyouts are
 * custom-painted and look the same under any look and feel.
 */
public final class SystemLookAndFeel {

    private SystemLookAndFeel() {
    }

    /**
     * Installs the platform look and feel, keeping the current one if it cannot be loaded.
     *
     * @return {@code true} if it was installed
     */
    public static boolean install() {
        return install(UIManager.getSystemLookAndFeelClassName());
    }

    /**
     * Installs a look and feel, keeping the current one if it cannot be loaded.
     *
     * @param className the look and feel class
     * @return {@code true} if it was installed
     */
    static boolean install(String className) {
        try {
            UIManager.setLookAndFeel(className);
            return true;
        } catch (ReflectiveOperationException | UnsupportedLookAndFeelException | ClassCastException e) {
            return false;
        }
    }
}
