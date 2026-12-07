package hu.training.calculator.ui;

import hu.training.calculator.command.BasicCommand;
import hu.training.calculator.command.BinaryOperationCommand;
import hu.training.calculator.command.Command;
import hu.training.calculator.command.DigitCommand;
import hu.training.calculator.command.UnaryOperationCommand;
import hu.training.calculator.core.BinaryOperation;
import hu.training.calculator.core.UnaryOperation;

import java.awt.event.KeyEvent;
import java.util.List;
import java.util.stream.Stream;
import javax.swing.Icon;

/**
 * The declarative tables of the keypad and the memory row: labels, commands, looks,
 * descriptions and keyboard shortcuts.
 */
final class KeySpecs {

    /** The number of keypad columns. */
    static final int COLUMNS = 4;

    private static final float SIZE = Theme.keyFont().getSize2D();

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
                        "Percentage", Shortcut.typed('%')),
                text("key.clearEntry", "CE", BasicCommand.CLEAR_ENTRY, ButtonStyle.FUNCTION, EnablePolicy.ALWAYS,
                        "Clear entry", Shortcut.key(KeyEvent.VK_DELETE)),
                text("key.clear", "C", BasicCommand.CLEAR, ButtonStyle.FUNCTION, EnablePolicy.ALWAYS,
                        "Clear", Shortcut.key(KeyEvent.VK_ESCAPE)),
                icon("key.backspace", new VectorIcon(IconShape.BACKSPACE), BasicCommand.BACKSPACE,
                        ButtonStyle.FUNCTION, EnablePolicy.ALWAYS, "Backspace", Shortcut.key(KeyEvent.VK_BACK_SPACE)),

                icon("key.reciprocal", formula(FormulaIcon.superscript("1", SIZE), FormulaIcon.normal("\u2044", SIZE),
                                FormulaIcon.variable("x", SIZE)),
                        unary(UnaryOperation.RECIPROCAL), ButtonStyle.FUNCTION, EnablePolicy.NO_ERROR,
                        "Reciprocal", Shortcut.typed('R'), Shortcut.typed('r')),
                icon("key.square", formula(FormulaIcon.variable("x", SIZE), FormulaIcon.superscript("2", SIZE)),
                        unary(UnaryOperation.SQUARE), ButtonStyle.FUNCTION, EnablePolicy.NO_ERROR,
                        "Square", Shortcut.typed('Q'), Shortcut.typed('q')),
                icon("key.squareRoot", formula(FormulaIcon.superscript("2", SIZE), FormulaIcon.normal("\u221A", SIZE),
                                FormulaIcon.variable("x", SIZE)),
                        unary(UnaryOperation.SQUARE_ROOT), ButtonStyle.FUNCTION, EnablePolicy.NO_ERROR,
                        "Square root", Shortcut.typed('@')),
                operator("key.divide", IconShape.DIVIDE, BinaryOperation.DIVIDE, "Divide by", '/'),

                digit(7), digit(8), digit(9),
                operator("key.multiply", IconShape.MULTIPLY, BinaryOperation.MULTIPLY, "Multiply by", '*'),
                digit(4), digit(5), digit(6),
                operator("key.subtract", IconShape.MINUS, BinaryOperation.SUBTRACT, "Minus", '-'),
                digit(1), digit(2), digit(3),
                operator("key.add", IconShape.PLUS, BinaryOperation.ADD, "Plus", '+'),

                icon("key.negate", formula(FormulaIcon.superscript("+", SIZE), FormulaIcon.normal("/", SIZE),
                                FormulaIcon.subscript("\u2212", SIZE)),
                        unary(UnaryOperation.NEGATE), ButtonStyle.DIGIT, EnablePolicy.NO_ERROR,
                        "Positive negative", Shortcut.key(KeyEvent.VK_F9)),
                digit(0),
                new KeySpec("key.decimal", String.valueOf(decimalSeparator), null, BasicCommand.DECIMAL_POINT,
                        ButtonStyle.DIGIT, EnablePolicy.NO_ERROR, "Decimal separator",
                        Stream.of(decimalSeparator, '.', ',').distinct().map(Shortcut::typed).toList()),
                icon("key.equals", new VectorIcon(IconShape.EQUALS), BasicCommand.EQUALS, ButtonStyle.ACCENT,
                        EnablePolicy.ALWAYS, "Equals", Shortcut.key(KeyEvent.VK_ENTER), Shortcut.typed('=')));
    }

    /**
     * Returns the memory keys, from left to right; the memory list toggle follows them.
     *
     * @return the keys
     */
    static List<KeySpec> memory() {
        return List.of(
                memory("memory.clear", "MC", BasicCommand.MEMORY_CLEAR, EnablePolicy.MEMORY,
                        "Clear all memory", KeyEvent.VK_L),
                memory("memory.recall", "MR", BasicCommand.MEMORY_RECALL, EnablePolicy.MEMORY,
                        "Memory recall", KeyEvent.VK_R),
                memory("memory.add", "M+", BasicCommand.MEMORY_ADD, EnablePolicy.NO_ERROR,
                        "Memory add", KeyEvent.VK_P),
                memory("memory.subtract", "M\u2212", BasicCommand.MEMORY_SUBTRACT, EnablePolicy.NO_ERROR,
                        "Memory subtract", KeyEvent.VK_Q),
                memory("memory.store", "MS", BasicCommand.MEMORY_STORE, EnablePolicy.NO_ERROR,
                        "Memory store", KeyEvent.VK_M));
    }

    private static KeySpec digit(int digit) {
        String text = String.valueOf(digit);
        return new KeySpec("key." + digit, text, null, new DigitCommand(digit), ButtonStyle.DIGIT,
                EnablePolicy.ALWAYS, null, List.of(Shortcut.typed(text.charAt(0))));
    }

    private static KeySpec operator(String name, IconShape shape, BinaryOperation operation, String description,
                                    char key) {
        return icon(name, new VectorIcon(shape), new BinaryOperationCommand(operation), ButtonStyle.FUNCTION,
                EnablePolicy.NO_ERROR, description, Shortcut.typed(key));
    }

    private static KeySpec memory(String name, String text, Command command, EnablePolicy policy,
                                  String description, int key) {
        return text(name, text, command, ButtonStyle.FLAT, policy, description, Shortcut.ctrl(key));
    }

    private static KeySpec text(String name, String text, Command command, ButtonStyle style, EnablePolicy policy,
                                String description, Shortcut... shortcuts) {
        return new KeySpec(name, text, null, command, style, policy, description, List.of(shortcuts));
    }

    private static KeySpec icon(String name, Icon icon, Command command, ButtonStyle style, EnablePolicy policy,
                                String description, Shortcut... shortcuts) {
        return new KeySpec(name, "", icon, command, style, policy, description, List.of(shortcuts));
    }

    private static Command unary(UnaryOperation operation) {
        return new UnaryOperationCommand(operation);
    }

    private static Icon formula(FormulaIcon.Run... runs) {
        return new FormulaIcon(Theme.keyFont(), List.of(runs));
    }
}
