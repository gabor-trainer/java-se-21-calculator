# Entering numbers and basic operations

## Entering numbers

Numbers can be entered with the digit keys of the keypad or with the computer's keyboard. Both the number row at the
top of the keyboard and the numeric keypad can be used.

- **Decimal point:** use the **.** key, or press <kbd>.</kbd> or <kbd>,</kbd> on the keyboard. The display always
  shows the decimal separator of the regional format. If the number already has a decimal point, further ones are
  ignored.
- **Number of digits:** a number can have at most **16 significant digits**. The program ignores any further digits.
  For numbers that start with `0.`, the leading zero does not count towards the 16 digits.
- **Grouping while typing:** the program groups the number in thousands while you type it, for example `1,234,567`.
- **Zeros while typing:** while a number is being entered, the decimal point and trailing zeros are kept (`12.`,
  `1.50`). They disappear only after the calculation.

> **Tip:** If you start a number with the decimal point, the program adds the zero in front automatically: pressing
> `.` `5` gives `0.5`.

## Correcting and clearing

| Key | Keyboard | Effect |
|---|---|---|
| **⌫** (*Backspace*) | <kbd>Backspace</kbd> | Deletes the last character of the number being entered. When no digits are left, `0` remains. |
| **CE** (*Clear entry*) | <kbd>Delete</kbd> | Clears the number just entered, but keeps the operation in progress. |
| **C** (*Clear*) | <kbd>Esc</kbd> | Clears everything: the number entered, the operation in progress and the expression line. |

In some situations the clear keys behave differently:

- The **⌫** key edits only the number *being entered*. The result of a function or a value recalled from memory cannot
  be deleted digit by digit: in that case the key does nothing.
- After **=** is pressed, the **⌫** key clears only the expression line. The result stays on the display.
- After **=** is pressed, and when an error message is shown, **CE** clears everything, just like **C**.

> **Note:** **C** and **CE** do **not** clear the memory or the history. Separate keys do that (see
> [Memory](07-memory.md) and [History](08-history.md)).

**Example – correcting a typo with the CE key:**

| Key presses | Expression line | Display |
|---|---|---|
| `5` `+` `3` | `5 +` | `3` |
| **CE** | `5 +` | `0` |
| `4` `=` | `5 + 4 =` | `9` |

## The four basic operations

| Key | Keyboard | Operation | Sign in the expression line |
|---|---|---|---|
| **+** | <kbd>+</kbd> | addition | `+` |
| **−** | <kbd>-</kbd> | subtraction | `−` |
| **×** | <kbd>*</kbd> | multiplication | `×` |
| **÷** | <kbd>/</kbd> | division | `÷` |
| **=** | <kbd>Enter</kbd> or <kbd>=</kbd> | finish the calculation | `=` |

A simple calculation goes like this:

1. Enter the first number, for example `1234.5`.
2. Press an operator key, for example **+**. The expression line shows `1,234.5 +`.
3. Enter the second number, for example `678`.
4. Press **=**. The expression line shows the complete calculation (`1,234.5 + 678 =`), and the display shows the
   result (`1,912.5`).

![A finished addition](../images/result.png)

## Order of execution

Like the *Standard* mode of Windows Calculator, the program uses **immediate execution**: it carries out the operations
in the order in which they were entered. The usual mathematical rule of “multiplication and division before addition”
does **not** apply here.

| Key presses | Result | Explanation |
|---|---|---|
| `2` `+` `3` `×` `4` `=` | `20` | First 2 + 3 = 5, then 5 × 4 = 20. |

When you press another operator key, the program calculates the intermediate result so far and shows it on the
display. In the example above, the display already shows `5` when **×** is pressed.

> **Tip:** To calculate in the conventional order of operations (for example 2 + 3 × 4 = 14), do the multiplication
> first and add the rest to its result: `3` `×` `4` `+` `2` `=`.

## Changing the operator

If you pressed the wrong operator key, simply press the right one: if no number was entered between the two operator
keys, the program uses the last operator.

| Key presses | Result |
|---|---|
| `5` `+` `×` `3` `=` | `15` (**×** replaces **+**) |

## Special uses of the equals key

| Key presses | Expression line | Result | Explanation |
|---|---|---|---|
| `5` `+` `=` | `5 + 5 =` | `10` | If the second number is missing, the program uses the first one in its place. |
| `2` `+` `3` `=` `=` | `5 + 3 =` | `8` | Pressing **=** again repeats the last operation. |
| `2` `+` `3` `=` `10` `=` | `10 + 3 =` | `13` | After a new number is entered, **=** applies the last operation to the new number. |
| `2` `+` `3` `=` `×` `4` `=` | `5 × 4 =` | `20` | You can continue calculating with the result directly. |
| `5` `=` | `5 =` | `5` | Without an operation, **=** only confirms the number entered. |

> **Tip:** The repeated equals key is handy for sequences. For example, the key presses `1000` `×` `1.05` `=` `=` `=`
> show the value of a deposit of 1,000 at 5% annual interest, year by year: `1,050`, `1,102.5`, `1,157.625`.

## Starting a new calculation

A number entered after **=** starts a new calculation: it replaces the content of the display. The **C** key or the
<kbd>Esc</kbd> key restores the complete initial state.

Every finished calculation (that is, every operation completed with the **=** key) is added to the
[history](08-history.md).
