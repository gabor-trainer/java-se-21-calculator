# Error messages and troubleshooting

## Error messages

If a calculation cannot be carried out, the main display shows an error message in place of the result. The expression
line shows the expression that caused the error.

![Error message after a division by zero](../images/error-message.png)

| Message | When does it appear? | Example |
|---|---|---|
| *Cannot divide by zero* | A non-zero number is divided by zero, or the reciprocal of zero is requested. | `5` `÷` `0` `=`; `0` **¹⁄ₓ** |
| *Result is undefined* | Zero is divided by zero. | `0` `÷` `0` `=` |
| *Invalid input* | The square root of a negative number is requested. | `9` **+/−** **²√x** |
| *Overflow* | The absolute value of the result reaches 10¹⁰⁰⁰⁰. This can also happen with memory operations. | `10` followed by **x²** fourteen times |

## What happens after an error?

While the error message is shown:

- the operator and function keys, **%**, **+/−**, the decimal point and the memory keys are **disabled** (grey), and
  their keyboard shortcuts do not work either;
- the digits and the **CE**, **C**, **⌫** and **=** keys can be used;
- the menu, the history and the *Keep on top* button can still be used;
- the content of the memory and the history does not change.

## Continuing after an error

There are several ways to continue from an error message:

| What to do | Result |
|---|---|
| Enter a digit. | The error message disappears, and a new number is started. |
| Press the **C**, **CE**, **⌫** or **=** key, or <kbd>Esc</kbd>, <kbd>Delete</kbd>, <kbd>Backspace</kbd> or <kbd>Enter</kbd>. | The calculator returns to its initial state, and the display shows `0`. |
| Choose an entry from the history. | The chosen result is shown on the display. |
| Press <kbd>Ctrl</kbd>+<kbd>Z</kbd>. | The state before the error is restored, and the calculation can be corrected. |

> **Tip:** <kbd>Ctrl</kbd>+<kbd>Z</kbd> is the most convenient: after `5` `÷` `0` `=`, for example, it gives you back
> the `5 ÷ 0` state, and you only need to enter the correct divisor.

## Troubleshooting

| Symptom | Possible cause | Solution |
|---|---|---|
| The program does not start, and the `java` command is not recognized. | Java is not installed, or it is not on the search path (`PATH`). | Install a Java 21 or newer runtime, then open a new command prompt. |
| An `UnsupportedClassVersionError` message appears at startup. | The installed Java is too old. | Install Java 21 or newer. To check: `java -version`. |
| Double-clicking the `.jar` file does nothing, or opens an archive program. | The `.jar` file type is not associated with Java. | Start the program from the command line: `java -jar calculator-1.0.0-SNAPSHOT.jar`. |
| The text and icons look different from the pictures in this guide. | The *Segoe UI* font is not available (for example on a system other than Windows). | This is not an error: the program works correctly with the system font too. |
| The numbers use different separators than this guide. | The operating system's regional format is not US English. | This is not an error: the program follows the regional settings. See [Number format](06-the-display-and-number-format.md#number-format). |
| A key is grey and cannot be pressed. | The key cannot be used in the current situation (empty memory or error message). | See [Disabled keys](03-the-user-interface.md#disabled-keys). After an error, press **C**. |
| Numbers cannot be typed on the keyboard. | The calculator window is not active. | Click the calculator window, then try again. |
| The number does not get longer: further digits are not added. | A number can have at most 16 significant digits. | This is an intentional limit of the program. |
| The result contains the letter `e`, for example `1.e+16`. | The number is shown in scientific notation. | See [Scientific notation](06-the-display-and-number-format.md#scientific-notation). |
| `2 + 3 × 4` gives `20`, not `14`. | The program uses immediate execution, in the order of input. | See [Order of execution](04-entering-numbers-and-basic-operations.md#order-of-execution). |
| The memory or the history is empty after a restart. | The program saves nothing. | This is the intended behaviour of the program. |
