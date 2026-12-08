# Frequently asked questions

### Why does the program not follow the mathematical order of operations?

The program follows the *Standard* mode of Windows Calculator, which, like conventional pocket calculators, carries out
every operation immediately, in the order of input. This way the intermediate result is visible after every step. In
detail: [Order of execution](04-entering-numbers-and-basic-operations.md#order-of-execution).

### Why does `50` `%` give `0`?

The percent key makes sense only with an operation in progress, because only then does it know what to take the
percentage of. Without an operation the result is `0`, just as in Windows Calculator. In detail:
[Percentages](05-functions-and-percentages.md#percentages).

### What is the difference between the C and CE keys?

**CE** (*Clear entry*) clears only the number just entered, so a mistyped number can be corrected without losing the
calculation in progress. **C** (*Clear*) clears everything and starts a new calculation. Neither of them clears the
memory or the history.

### How many values can I store in memory?

Practically any number: every **MS** puts a new value at the top of the list. **M+**, **M−** and **MR** always work
with the top (most recent) value; the others can be recalled from the memory list (**M∨**).

### Is my data kept after the program is closed?

No. The memory, the history and the undo steps exist only while the program is running.

### Can I change the number format?

Yes. The number format follows the regional format settings of the operating system. Change the regional format there
(on Windows: **Settings › Time & language › Language & region › Regional format**), then restart the program. The
labels themselves (tooltips, menu items, error messages) are available in English only.

### How can I copy a result into another program?

The program does not support the clipboard yet. The result has to be typed over by hand. The *Keep on top* function
helps here: it keeps the calculator above the window of the other program.

### Why is `0.6666666666666667` the result of `2` `÷` `3`, when the exact value is a recurring decimal?

The display has room for at most 16 significant digits, so the program rounds. The internal calculations are more
precise (34 digits), so the rounding does not spoil further calculations: `2` `÷` `3` `×` `3` `=` gives exactly `2`.

### Is there a scientific or programmer mode?

No. The program implements the *Standard* mode only.

### Can the window be made larger?

Yes. The window can be enlarged, and the keys grow in proportion. It cannot be made smaller than its initial size,
though.
