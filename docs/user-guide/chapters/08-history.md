# History

The program remembers finished calculations, so you can look at them later and reuse their results.

## What goes into the history?

Every calculation that was completed with the **=** key and actually performed an operation. For example,
`2` `+` `3` `×` `4` `=` goes into the history, but nothing is added when you just enter a number and press **=**
(`5` `=`), or when the calculation ends in an error.

The program keeps the **100 most recent** calculations. With each new calculation beyond that, the oldest entry is
removed. The history is lost when the program is closed.

## Opening the history

Open the history with the **clock icon** on the right of the header, or with <kbd>Ctrl</kbd>+<kbd>H</kbd>. The list
appears in place of the keypad, starting with the most recent calculation. Each entry has two lines: the expression in
small grey text at the top, and the result in large text below it.

![The history list with three calculations](../images/history.png)

The figure above shows the following three calculations (from bottom to top, in chronological order):

| Key presses | Expression | Result |
|---|---|---|
| `2` `+` `3` `×` `4` `=` | `5 × 4 =` | `20` |
| `100` `−` `15` `%` `=` | `100 − 15 =` | `85` |
| `1` `÷` `3` `=` | `1 ÷ 3 =` | `0.3333333333333333` |

> **Note:** An entry always shows the last step. For a chained calculation (`2 + 3 × 4`) the expression is therefore
> `5 × 4 =`, because the program had already done the addition before the multiplication.

## Reusing an earlier result

Click the entry you want. The result goes to the display, the list closes, and you can use the number just as if you
had typed it: you can calculate with it, store it in memory, and so on.

An earlier result can be recalled even after an error message: the error message then disappears and the chosen
result is shown.

## Clearing the history

The **trash can icon** (*Clear history*) in the bottom right corner of the list clears all entries. An empty list shows
the text *There's no history yet*.

> **Tip:** If you cleared the history by mistake, [undo](09-undo-and-redo.md) (<kbd>Ctrl</kbd>+<kbd>Z</kbd>) restores it.

## Closing the history

To close the list, press the clock icon again, press <kbd>Ctrl</kbd>+<kbd>H</kbd>, or press <kbd>Esc</kbd>.
