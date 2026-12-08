# Undo and redo

The program remembers every change, so any step can be undone. This applies not only to the numbers entered and the
operations, but also to changes to the memory and the history.

## Usage

| Action | Keyboard | Menu item | Effect |
|---|---|---|---|
| Undo | <kbd>Ctrl</kbd>+<kbd>Z</kbd> | *Undo* | Restores the state before the most recent change. |
| Redo | <kbd>Ctrl</kbd>+<kbd>Y</kbd> | *Redo* | Carries out the most recently undone change again. |

Both actions are also available from the menu opened with the **menu button** (☰) on the left edge of the header. The
menu items show their keyboard shortcuts in grey. A menu item that cannot be used is dimmed. For example, at startup
there is nothing to undo yet, and redo is possible only after an undo.

![The menu with Undo and Redo](../images/menu.png)

When a menu item is chosen, the menu closes and the program carries out the action.

## What can be undone?

Every key press that changed the state of the calculator, for example:

- entering digits and the decimal point, and clearing (**⌫**, **CE**, **C**);
- operations, functions and pressing **=**;
- memory operations (**MS**, **M+**, **M−**, **MC**), including clearing the whole memory;
- clearing the history;
- recalling a history or memory entry.

Undo restores the complete state: the display, the expression line, the operation in progress, the memory and the
history.

Steps that do not affect the calculation **cannot** be undone: opening and closing flyouts, and switching *Keep on
top* on and off. Key presses without effect (for example entering a 17th digit, or **⌫** on a display that already
shows zero) do not count as separate steps, so you do not have to undo them one by one.

## Limits

- The program remembers the **100 most recent** steps; you cannot go back further.
- If you make a new change after an undo, the undone steps can no longer be redone.
- The undo history is lost when the program is closed.

## Example

| Step | Key press | Display | Memory |
|---|---|---|---|
| 1. | `42` **MS** | `42` | 42 |
| 2. | **MC** (by mistake) | `42` | empty |
| 3. | <kbd>Ctrl</kbd>+<kbd>Z</kbd> | `42` | 42 |
| 4. | <kbd>Ctrl</kbd>+<kbd>Y</kbd> | `42` | empty |
