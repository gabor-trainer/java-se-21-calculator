package hu.training.calculator.ui;

import hu.training.calculator.command.BasicCommand;
import hu.training.calculator.command.BinaryOperationCommand;
import hu.training.calculator.command.Command;
import hu.training.calculator.command.DigitCommand;
import hu.training.calculator.command.UnaryOperationCommand;
import hu.training.calculator.core.BinaryOperation;
import hu.training.calculator.core.UnaryOperation;

import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.Icon;
import javax.swing.KeyStroke;

/**
 * The declarative tables of the keypad and the memory row: labels, commands, looks, tool tips
 * and keyboard shortcuts.
 */
final class KeySpecs {

    /** The number of keypad columns. */
    static final int COLUMNS = 4;

    private static final float SIZE = Theme.KEY_FONT_SIZE;

    private KeySpecs() {
    }

    /**
     * Returns the keypad, row by row.
     *
     * @param decimalSeparator the label of the decimal separator key
     * @return the keys, {@value #COLUMNS} per row
     */
    static List<KeySpec> keypad(char decimalSeparator) {
        return List.of(
                text("key.percent", "%", BasicCommand.PERCENT, ButtonStyle.FUNCTION, EnablePolicy.NO_ERROR,
                        "Percentage (%)", typed('%')),
                text("key.clearEntry", "CE", BasicCommand.CLEAR_ENTRY, ButtonStyle.FUNCTION, EnablePolicy.ALWAYS,
                        "Clear entry (Delete)", List.of(pressed(KeyEvent.VK_DELETE))),
                text("key.clear", "C", BasicCommand.CLEAR, ButtonStyle.FUNCTION, EnablePolicy.ALWAYS,
                        "Clear (Esc)", List.of()),
                icon("key.backspace", new VectorIcon(IconShape.BACKSPACE), BasicCommand.BACKSPACE,
                        ButtonStyle.FUNCTION, EnablePolicy.ALWAYS, "Backspace",
                        List.of(pressed(KeyEvent.VK_BACK_SPACE))),

                icon("key.reciprocal", formula(FormulaIcon.superscript("1", SIZE), FormulaIcon.normal("\u2044", SIZE),
                                FormulaIcon.variable("x", SIZE)),
                        unary(UnaryOperation.RECIPROCAL), ButtonStyle.FUNCTION, EnablePolicy.NO_ERROR,
                        "Reciprocal (R)", typed('r', 'R')),
                icon("key.square", formula(FormulaIcon.variable("x", SIZE), FormulaIcon.superscript("2", SIZE)),
                        unary(UnaryOperation.SQUARE), ButtonStyle.FUNCTION, EnablePolicy.NO_ERROR,
                        "Square (Q)", typed('q', 'Q')),
                icon("key.squareRoot", formula(FormulaIcon.superscript("2", SIZE), FormulaIcon.normal("\u221A", SIZE),
                                FormulaIcon.variable("x", SIZE)),
                        unary(UnaryOperation.SQUARE_ROOT), ButtonStyle.FUNCTION, EnablePolicy.NO_ERROR,
                        "Square root (@)", typed('@')),
                operator("key.divide", IconShape.DIVIDE, BinaryOperation.DIVIDE, "Divide by (/)", '/'),

                digit(7), digit(8), digit(9),
                operator("key.multiply", IconShape.MULTIPLY, BinaryOperation.MULTIPLY, "Multiply by (*)", '*'),
                digit(4), digit(5), digit(6),
                operator("key.subtract", IconShape.MINUS, BinaryOperation.SUBTRACT, "Minus (-)", '-'),
                digit(1), digit(2), digit(3),
                operator("key.add", IconShape.PLUS, BinaryOperation.ADD, "Plus (+)", '+'),

                icon("key.negate", formula(FormulaIcon.superscript("+", SIZE), FormulaIcon.normal("/", SIZE),
                                FormulaIcon.subscript("\u2212", SIZE)),
                        unary(UnaryOperation.NEGATE), ButtonStyle.DIGIT, EnablePolicy.NO_ERROR,
                        "Positive negative (F9)", List.of(pressed(KeyEvent.VK_F9))),
                digit(0),
                text("key.decimal", String.valueOf(decimalSeparator), BasicCommand.DECIMAL_POINT, ButtonStyle.DIGIT,
                        EnablePolicy.NO_ERROR, "Decimal separator", typed('.', ',')),
                icon("key.equals", new VectorIcon(IconShape.EQUALS), BasicCommand.EQUALS, ButtonStyle.ACCENT,
                        EnablePolicy.ALWAYS, "Equals (Enter)",
                        concat(List.of(pressed(KeyEvent.VK_ENTER)), typed('='))));
    }

    /**
     * Returns the memory keys, from left to right; the memory list toggle follows them.
     *
     * @return the keys
     */
    static List<KeySpec> memory() {
        return List.of(
                memory("memory.clear", "MC", BasicCommand.MEMORY_CLEAR, EnablePolicy.MEMORY,
                        "Clear all memory (Ctrl+L)", KeyEvent.VK_L),
                memory("memory.recall", "MR", BasicCommand.MEMORY_RECALL, EnablePolicy.MEMORY,
                        "Memory recall (Ctrl+R)", KeyEvent.VK_R),
                memory("memory.add", "M+", BasicCommand.MEMORY_ADD, EnablePolicy.NO_ERROR,
                        "Memory add (Ctrl+P)", KeyEvent.VK_P),
                memory("memory.subtract", "M\u2212", BasicCommand.MEMORY_SUBTRACT, EnablePolicy.NO_ERROR,
                        "Memory subtract (Ctrl+Q)", KeyEvent.VK_Q),
                memory("memory.store", "MS", BasicCommand.MEMORY_STORE, EnablePolicy.NO_ERROR,
                        "Memory store (Ctrl+M)", KeyEvent.VK_M));
    }

    private static KeySpec digit(int digit) {
        char character = Character.forDigit(digit, 10);
        return text("key." + digit, String.valueOf(digit), new DigitCommand(digit), ButtonStyle.DIGIT,
                EnablePolicy.ALWAYS, null, typed(character));
    }

    private static KeySpec operator(String name, IconShape shape, BinaryOperation operation, String toolTip,
                                    char key) {
        return icon(name, new VectorIcon(shape), new BinaryOperationCommand(operation), ButtonStyle.FUNCTION,
                EnablePolicy.NO_ERROR, toolTip, typed(key));
    }

    private static KeySpec memory(String name, String text, Command command, EnablePolicy policy, String toolTip,
                                  int key) {
        return text(name, text, command, ButtonStyle.FLAT, policy, toolTip,
                List.of(KeyStroke.getKeyStroke(key, InputEvent.CTRL_DOWN_MASK)));
    }

    private static KeySpec text(String name, String text, Command command, ButtonStyle style, EnablePolicy policy,
                                String toolTip, List<KeyStroke> keyStrokes) {
        return new KeySpec(name, text, null, command, style, policy, toolTip, keyStrokes);
    }

    private static KeySpec icon(String name, Icon icon, Command command, ButtonStyle style, EnablePolicy policy,
                                String toolTip, List<KeyStroke> keyStrokes) {
        return new KeySpec(name, "", icon, command, style, policy, toolTip, keyStrokes);
    }

    private static Command unary(UnaryOperation operation) {
        return new UnaryOperationCommand(operation);
    }

    private static Icon formula(FormulaIcon.Run... runs) {
        return new FormulaIcon(Theme.regular(SIZE), List.of(runs));
    }

    private static List<KeyStroke> typed(char... characters) {
        List<KeyStroke> strokes = new ArrayList<>(characters.length);
        for (char character : characters) {
            strokes.add(KeyStroke.getKeyStroke(character));
        }
        return strokes;
    }

    private static KeyStroke pressed(int keyCode) {
        return KeyStroke.getKeyStroke(keyCode, 0);
    }

    private static List<KeyStroke> concat(List<KeyStroke> first, List<KeyStroke> second) {
        List<KeyStroke> all = new ArrayList<>(first);
        all.addAll(second);
        return all;
    }
}
