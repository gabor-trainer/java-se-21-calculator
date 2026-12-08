# The user interface

From top to bottom, the window has four parts: the **header**, the **display**, the **memory row** and the
**keypad**. In the figure below, the numbers mark the individual elements.

![Parts of the user interface](../images/ui-parts.png)

| # | Element | Description |
|---|---|---|
| 1 | Menu button (☰) | Opens the menu with **Undo** and **Redo**. Tooltip: *Open navigation*. |
| 2 | Mode name | The *Standard* label shows the mode of the calculator. The program has this one mode only. |
| 3 | Keep on top button | When switched on, the window stays above all other windows. Tooltip: *Keep on top*. |
| 4 | History button (clock icon) | Opens or closes the history list. Tooltip: *Open history flyout (Ctrl+H)*. |
| 5 | Expression line | Shows the calculation in progress in small grey text, for example `1,234.5 +`. |
| 6 | Main display | Shows the number being entered, the latest result or an error message in large text. |
| 7 | Memory row | The memory keys: **MC**, **MR**, **M+**, **M−**, **MS**, and the memory list key (**M∨**). |
| 8 | Keypad | The digits, the operators, the functions and the clear keys. |

## The header

On the left of the header is the menu button, next to it the mode name and the *Keep on top* button, and on the right
edge the history button.

### Keep on top

The button next to the *Standard* label switches the window to “keep on top”. The window then stays visible even when
you click another application. This is useful, for example, when you copy numbers into the calculator from a
spreadsheet or a web page.

When switched on, the button's icon changes and its tooltip becomes *Back to full view*. Click it again to return the
window to normal behaviour.

> **Note:** Unlike Windows Calculator, the program does not switch to a compact view here: the size and content of
> the window stay the same.

## The display

The display has two lines:

- the upper **expression line** shows the operation the calculator is working on, for example `5 + √(sqr(3))`. After
  a calculation is finished, it shows the complete expression with an equals sign, for example `1,234.5 + 678 =`;
- the lower **main display** shows the number entered or the result.

If a number or an error message does not fit on the main display, the font size is reduced automatically. If the
expression line is too long, its beginning is cut off and replaced by an ellipsis (`…`), because the end of the
expression, the part being edited, matters more.

## The keypad

![The keypad during an addition in progress](../images/operation-in-progress.png)

The keypad has 6 rows of 4 keys each:

| Column 1 | Column 2 | Column 3 | Column 4 |
|---|---|---|---|
| **%** – percent | **CE** – clear entry | **C** – clear all | **⌫** – delete last digit |
| **¹⁄ₓ** – reciprocal | **x²** – square | **²√x** – square root | **÷** – divide |
| **7** | **8** | **9** | **×** – multiply |
| **4** | **5** | **6** | **−** – subtract |
| **1** | **2** | **3** | **+** – add |
| **+/−** – change sign | **0** | **.** – decimal point | **=** – equals |

The colour of a key shows its role:

- the **white** keys are the digits, the decimal point and the sign change;
- the **light grey** keys are the operators, the functions and the clear keys;
- the **highlighted dark teal** key is the equals key.

When you hold the mouse pointer over a key, its **tooltip** appears after a moment, with the keyboard shortcut in
parentheses, for example *Square root (@)*.

### Disabled keys

In some situations certain keys appear **dimmed and grey**. They cannot be used then, and their keyboard shortcuts do
not work either:

- **MC**, **MR** and **M∨** can be used only when a value is stored in memory;
- while an error message is shown, the operator and function keys, the decimal point, the sign change and the memory
  keys are disabled. [Chapter 11](11-error-messages-and-troubleshooting.md) describes what to do after an error.

## Flyouts

The history, the memory list and the menu each appear on a **flyout** that temporarily takes the place of the keypad.
Only one flyout can be open at a time. A flyout closes:

- when you press the key that opened it again,
- when you press <kbd>Esc</kbd>,
- when you choose a list entry or a menu item: the flyout then closes automatically before the choice is carried out.

Keyboard shortcuts also work while a flyout is open, so you can, for example, type numbers while the history list is
visible.
