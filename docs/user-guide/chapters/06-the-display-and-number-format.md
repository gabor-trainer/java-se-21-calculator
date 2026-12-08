# The display and number format

## Number format

The program writes numbers in the format set in the regional settings of the operating system. With the US English
settings used in this guide:

- the **decimal separator is a point**: `0.25`;
- the digits of the integer part are grouped in threes, and the groups are separated by **commas**: `1,234,567.89`;
- negative numbers have a minus sign in front: `-1.5`.

This format applies equally to numbers being entered, to results, to the expression line, and to the memory and
history lists.

## Precision

The program calculates with a precision of **34 significant digits**, far more than the display shows. The display
shows at most **16 significant digits**, and rounds longer results.

Thanks to the high internal precision, calculations where conventional calculators show rounding errors give the
expected result here:

| Calculation | Result |
|---|---|
| `1` `÷` `3` `=` | `0.3333333333333333` |
| `1` `÷` `3` `×` `3` `=` | `1` |
| `1` `÷` `3` `×` `3` `−` `1` `=` | `0` |
| `2` `÷` `3` `=` | `0.6666666666666667` (the display rounds) |
| `0.1` `+` `0.2` `=` | `0.3` |

The program drops unnecessary trailing zeros from results: for example, `1.50` `×` `2` `=` gives `3`, not `3.00`.

## Scientific notation

If a number is too large, or needs too many decimal places, to be written with 16 digits, the program shows it in
**scientific notation**. The number then consists of a decimal fraction of at most 16 digits and an exponent that gives
the power of ten. The exponent is introduced by the letter `e`:

| Display | Meaning |
|---|---|
| `1.e+16` | 1 × 10¹⁶, that is 10,000,000,000,000,000 |
| `1.5e+20` | 1.5 × 10²⁰ |
| `3.333333333333333e-4` | 3.333… × 10⁻⁴, that is 0.0003333… |

Scientific notation is used when

- the absolute value of the number reaches 10¹⁶ (for example `9999999999999999` `+` `1` `=`), or
- writing the number exactly would need more than 16 decimal places (for example `1` `÷` `3000` `=`).

As in Windows Calculator, scientific notation shows the decimal point even when no digit follows it (`1.e+16`).

![A large number in scientific notation](../images/scientific-notation.png)

## Range of numbers

| Limit | Value | What happens when it is exceeded? |
|---|---|---|
| Largest absolute value | below 10¹⁰⁰⁰⁰ | The *Overflow* message appears in place of the result. |
| Smallest non-zero absolute value | 10⁻¹⁰⁰⁰⁰ | The program treats smaller results as zero. |

These limits are practically out of reach in everyday use. They occur only in extreme cases, for example when a number
is squared many times.

## Long numbers and expressions

- If a number or error message on the main display does not fit, the font size is reduced step by step until the
  text fits.
- If the expression line is too long, its **beginning** is cut off and replaced by an ellipsis (`…`). Widen the window
  to see the whole expression.
