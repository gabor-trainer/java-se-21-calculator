# Memory

The memory lets you put numbers aside to use them again later. The program's memory is not a single slot but a
**list**: any number of values can be stored in it. The most recently stored value is always at the top of the list.

## The memory keys

The memory keys are in the row below the display.

| Key | Keyboard | Tooltip | Effect |
|---|---|---|---|
| **MC** | <kbd>Ctrl</kbd>+<kbd>L</kbd> | *Clear all memory* | Clears all values in memory. |
| **MR** | <kbd>Ctrl</kbd>+<kbd>R</kbd> | *Memory recall* | Brings the most recently stored value to the display. |
| **M+** | <kbd>Ctrl</kbd>+<kbd>P</kbd> | *Memory add* | Adds the number on the display to the most recently stored value. |
| **M−** | <kbd>Ctrl</kbd>+<kbd>Q</kbd> | *Memory subtract* | Subtracts the number on the display from the most recently stored value. |
| **MS** | <kbd>Ctrl</kbd>+<kbd>M</kbd> | *Memory store* | Puts the number on the display at the top of the memory as a new value. |
| **M∨** | – | *Memory* | Opens or closes the memory list. |

Good to know:

- If the memory is empty, **M+** stores the number on the display, and **M−** stores its negative, as a new value.
- The **MC**, **MR** and **M∨** keys can be used only when a value is stored in memory.
- A digit entered after a memory operation starts a **new number**; it does not continue the one on the display.
- The **C** and **CE** keys do not clear the memory, but its content is lost when the program is closed.
- While an error message is shown, the memory keys are disabled.

## The memory list

The **M∨** key at the right end of the memory row opens the memory list, which appears in place of the keypad. The
list shows the stored values, starting with the most recent one.

![The memory list with three stored values](../images/memory-list.png)

The state in the figure above was created with the following key presses:

| Key presses | Memory content (top to bottom) |
|---|---|
| `25` **MS** | 25 |
| `100` **MS** | 100, 25 |
| `42` **MS** | 42, 100, 25 |
| `8` **M+** | 50, 100, 25 |

In the list:

- **clicking a value** brings it to the display and closes the list. This way any stored value can be recalled, not
  only the most recent one;
- the **trash can icon** (*Clear all memory*) in the bottom right corner clears the whole memory;
- if the memory is empty, the list shows the text *There's nothing saved in memory*.

To close the list, press the **M∨** key again or press <kbd>Esc</kbd>. The list also closes when the memory becomes
empty or an error message appears.

## Example: collecting subtotals

We want the total of a shopping trip, while working out the price of each item times its quantity separately:

| Step | Key presses | Display | Memory |
|---|---|---|---|
| Item 1: 3 × 450 | `3` `×` `450` `=` **M+** | `1,350` | 1,350 |
| Item 2: 2 × 1,290 | `2` `×` `1290` `=` **M+** | `2,580` | 3,930 |
| Return: 1 × 450 | `450` **M−** | `450` | 3,480 |
| Total | **MR** | `3,480` | 3,480 |

## Errors during a memory operation

If the result of an **M+** or **M−** operation would be too large, the *Overflow* error message appears, and the memory
content stays **unchanged**.
