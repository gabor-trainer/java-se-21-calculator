# Functions and percentages

## Single-operand functions

The keys in the second row of the keypad and in its bottom left corner always act on the **number shown on the
display**, and calculate the result immediately.

| Key | Keyboard | Function | Shown in the expression line | Example |
|---|---|---|---|---|
| **¹⁄ₓ** | <kbd>R</kbd> | reciprocal (1 divided by the number) | `1/(4)` | `4` → `0.25` |
| **x²** | <kbd>Q</kbd> | square | `sqr(3)` | `3` → `9` |
| **²√x** | <kbd>@</kbd> | square root | `√(9)` | `9` → `3` |
| **+/−** | <kbd>F9</kbd> | change sign | `negate(8)` | `8` → `-8` |

### A function within an operation in progress

If an operation is already in progress, the function acts on the **second number**. The expression line shows exactly
what happened:

| Key presses | Expression line | Display |
|---|---|---|
| `5` `+` `3` **x²** | `5 + sqr(3)` | `9` |
| `=` | `5 + sqr(3) =` | `14` |

Functions can also be nested. After the key presses `5` `+` `3` **x²** **²√x**, the expression line shows
`5 + √(sqr(3))` and the display shows `3`.

![Nested functions in the expression line](../images/function-in-expression.png)

If you do not enter a second number after the operator key, the function acts on the first number, and its result
becomes the second number. The key presses `9` `+` **²√x** `=`, for example, give `9 + √(9) =`, that is `12`.

### The special behaviour of the sign change

While a number is being entered, the **+/−** key **reverses the sign of the number entered**, and does not appear in
the expression line. So to enter a negative number, type the number and then press **+/−** (`1.5` **+/−** → `-1.5`).
Zero has no sign, so the key has no effect on it.

When the display shows the result of a calculation, **+/−** works as a function and appears in the expression line as
`negate(…)`.

### Invalid inputs

| Situation | Message |
|---|---|
| The reciprocal of zero (**¹⁄ₓ** on `0`) | *Cannot divide by zero* |
| The square root of a negative number | *Invalid input* |
| A result that is too large (for example after squaring many times) | *Overflow* |

[Chapter 11](11-error-messages-and-troubleshooting.md) explains what the messages mean and what to do.

## Percentages

The effect of the **%** key (keyboard: <kbd>%</kbd>) depends on the operation in progress. The key converts the number
shown on the display, and the calculation is finished with the **=** key.

| Operation in progress | Effect of **%** | Example | Result |
|---|---|---|---|
| addition or subtraction | Calculates that percentage of the first number. | `200` `+` `10` `%` `=` | `220` (10% of 200 is 20) |
| multiplication or division | Divides the number by one hundred. | `200` `×` `10` `%` `=` | `20` (200 × 0.1) |
| no operation in progress | The result is `0`. | `50` `%` | `0` |

After **%** is pressed, the display and the expression line already show the converted value. After the key presses
`200` `+` `10` `%`, for example, the expression line shows `200 + 20` and the display shows `20`.

### Practical examples

**Adding VAT:** adding 27% VAT to a net price of 15,000:

```text
15000  +  27  %  =       →  19,050
```

**Applying a discount:** the price of a 15,000 item with a 20% discount:

```text
15000  −  20  %  =       →  12,000
```

**A percentage of a number:** what is 12% of 8,500?

```text
8500  ×  12  %  =        →  1,020
```

> **Tip:** If you just need one hundredth of a number, divide it by one hundred: `50` `÷` `100` `=`.
