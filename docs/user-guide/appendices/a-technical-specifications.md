# Technical specifications

## Program properties

| Property | Value |
|---|---|
| Program name | Calculator |
| Version | 1.0.0-SNAPSHOT |
| Mode | Standard |
| Programming language, user interface | Java 21, Swing |
| Executable file | `calculator-1.0.0-SNAPSHOT.jar` |
| Initial and minimum window size | 320 × 470 pixels (without the frame) |
| User interface language | English |
| Number format | follows the regional format settings of the operating system; this guide shows US English (`en-US`) |
| Data storage | none; the program writes no files |

## Number representation

| Property | Value |
|---|---|
| Internal number representation | decimal (base ten), free of binary floating-point rounding errors |
| Internal precision | 34 significant digits, rounding half to even (“banker's rounding”) |
| Digits displayed | at most 16 significant digits, rounding half up |
| Digits that can be entered | at most 16 significant digits |
| Scientific notation | from 10¹⁶, or when more than 16 decimal places would be needed |
| Largest absolute value | below 10¹⁰⁰⁰⁰ (above it: *Overflow*) |
| Smallest non-zero absolute value | 10⁻¹⁰⁰⁰⁰ (below it: zero) |

## Capacities

| Property | Value |
|---|---|
| Values stored in memory | unlimited (depends on the available computer memory) |
| History | the 100 most recent calculations |
| Undo steps | the 100 most recent changes |

## Building the program from source

The program is built from source with the Maven Wrapper. Only a Java 21 or newer development kit (JDK) is needed;
Maven is downloaded automatically on first use.

| Command (Windows: `mvnw.cmd`, other systems: `./mvnw`) | Effect |
|---|---|
| `mvnw.cmd verify` | Compiles, runs the tests and the quality checks, and builds the `.jar` file. |
| `mvnw.cmd package` | Builds the `.jar` file into the `target` folder. |
| `mvnw.cmd compile exec:java` | Starts the program directly from the source code. |

## Building this guide

The source of this guide is written in Markdown, one file per chapter, in the `docs/user-guide` folder of the project.
The PDF version is built by the tool in the `docs/tools/pdf` folder, described in `docs/README.md`. The finished PDF is
`docs/Calculator-User-Guide.pdf`.
