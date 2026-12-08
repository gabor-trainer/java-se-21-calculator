# Calculator

> [!IMPORTANT]
> **This project is a Claude Code proof of concept.**
>
> | | |
> |---|---|
> | **Input** | A single screenshot of a calculator program, nothing else |
> | **Method** | Clean-room implementation: no source code, specification or design documents of the original were used |
> | **Design** | Claude Code made every architectural decision on its own |
> | **Design patterns** | Gang of Four patterns wherever they fit. Undo/redo is built on the **Command** pattern, together with **Memento** snapshots (see [Design patterns](#design-patterns)) |
> | **Time** | 1 hour in total |
> | **Cost** | USD 27.30 in API usage |

## The original prompt

The whole project was started by a single prompt, given together with the screenshot. It is translated from Hungarian
and condensed here:

> Set up an industry-standard Java 21 Maven project (`pom.xml`, standard directory layout; all tools are already installed).
> Build a fully working calculator with an aesthetic user interface very similar to the attached screenshot. Write
> well-structured Java that follows best practices, use Gang of Four design patterns wherever possible, and leave no
> technical debt. Cover the entire source code with unit tests at full coverage, using JUnit and, if needed, a mocking
> framework of your choice. Choose the UI technology yourself (an ANSI console, Swing or anything else), but do not
> overcomplicate it, and make it at least minimally aesthetic.
>
> Do not ask me questions, because I will not have time to answer. Make every architectural decision on your own, and
> work autonomously with parallel agents until you reach the definition of done: a fully tested, professionally
> implemented Java application whose user interface closely resembles the one I gave you, and a calculator that works.
> Optional nice-to-have: undo/redo. If anything could block you, raise it now, not two hours into the work.

## About the application

A desktop calculator in Java 21 and Swing, modelled on the calculator in the reference screenshot (*Standard* mode).
It has memory, history, undo/redo and keyboard support.

<p align="center">
  <img src="docs/kezikonyv/kepek/eredmeny.png" alt="The calculator after computing 1 234,5 + 678" width="300">
  &nbsp;&nbsp;
  <img src="docs/kezikonyv/kepek/elozmenyek.png" alt="The calculator with the history flyout open" width="300">
</p>
<p align="center"><em>Left: a finished calculation. Right: the history flyout. Separators follow the regional settings (here Hungarian).</em></p>

## Features

- **Arithmetic and functions:** `+ − × ÷`, percent, `1/x`, `x²`, `√x` and `+/−`.
- **Immediate execution, as in the original:**
  - operators chain without precedence (`2 + 3 × 4 =` gives `20`);
  - pressing `=` again repeats the last operation (`2 + 3 = =` gives `8`);
  - `5 + =` gives `10`.
- **Precise arithmetic:** `BigDecimal` with 34 significant digits. The display shows up to 16 digits, with digit grouping and
  scientific notation (`1.e+16`) for very large or small values. Separators follow the operating system's regional format
  settings (for example `1 234,5` with Hungarian settings).
- **Clear error messages:** for example *Cannot divide by zero*, *Result is undefined*, *Invalid input* and *Overflow*.
- **Memory:** `MC`, `MR`, `M+`, `M−` and `MS`. Stored values form a stack, and `M∨` opens the list of them.
- **History:** the 100 most recent calculations. Click an entry to reuse its result.
- **Undo/redo:** covers every change, including memory and history (`Ctrl+Z` / `Ctrl+Y`, or the ≡ menu).
- **Keep on top:** the button next to the title keeps the window above other windows.
- **Flyouts:** history, memory and the ≡ menu open over the keypad as in the original. Clicking outside a flyout closes it, and it
  can also be used from the keyboard. Every key has an accessible name for screen readers.

## Requirements

- JDK 21 or newer.
- Nothing else: the Maven Wrapper downloads Maven 3.10.2 on first use.

## Build and run

```shell
./mvnw verify                                  # compile, test, enforce 100% coverage, package
java -jar target/calculator-1.0.0-SNAPSHOT.jar # run the packaged application
./mvnw compile exec:java                       # or run straight from the sources
```

On Windows, use `mvnw.cmd` in place of `./mvnw`.

## Keyboard shortcuts

| Key | Action | Key | Action |
|---|---|---|---|
| `0`–`9` | Digits (main row and numpad) | `Esc` | C, or close the open flyout |
| `.` or `,` | Decimal separator | `Delete` | CE |
| `+ - * /` | Operators | `Backspace` | Delete last digit |
| `Enter` or `=` | Equals | `F9` | `+/−` |
| `%` | Percent | `r` | `1/x` |
| `q` | `x²` | `@` | `√x` |
| `Ctrl+M` | MS | `Ctrl+R` | MR |
| `Ctrl+P` | M+ | `Ctrl+Q` | M− |
| `Ctrl+L` | MC | `Ctrl+H` | Show or hide history |
| `Ctrl+Z` | Undo | `Ctrl+Y` | Redo |

Inside an open flyout, `↑`/`↓` select an entry, `Enter` picks it and `Esc` closes the flyout. Every key shows its shortcut in
its tooltip.

## Architecture

The application follows **Model–View–Controller**. Each layer depends only on the layers below it.

```
ui ──► controller ──► command ──► core
```

| Package | Responsibility |
|---|---|
| `core` | The model, which has no UI dependencies: `CalculatorEngine` (input state machine), `BinaryOperation` / `UnaryOperation`, `NumberFormatter`, `Memory`, `History`, and the `Calculator` facade |
| `command` | One immutable command per user action |
| `controller` | `CalculatorController`: executes commands, keeps undo/redo, publishes a `DisplayModel` to the views |
| `ui` | Swing view: custom-painted keys, vector icons, display, flyouts and key bindings |

### Design patterns

| Pattern | Where |
|---|---|
| Command | The sealed `Command` hierarchy (`DigitCommand`, `BinaryOperationCommand`, `BasicCommand`, …). Buttons and keyboard shortcuts share the same commands. |
| Memento | `Calculator` and `CalculatorEngine` are the originators. `CalculatorMemento` and `EngineState` are the mementos. `UndoRedoManager` is the caretaker. An undo step is recorded only if a command changed the state. |
| Observer | `CalculatorController` notifies `CalculatorListener`s, such as `CalculatorPanel`, with an immutable `DisplayModel`. |
| Strategy | Each `BinaryOperation` and `UnaryOperation` constant computes its own result and describes itself in the expression line. In the UI, `EnablePolicy` (when a key is enabled) and `ButtonState` (colours) are strategies too. |
| Template Method | `BinaryOperation.apply` and `UnaryOperation.apply` call an operation-specific `compute` step, then normalize the result in a shared way. `KeyButtonUI` customizes Swing's `BasicButtonUI`. |
| Facade | `Calculator` hides the engine, memory and history behind one interface. |
| Factory | `KeypadFactory` builds the keypad from the declarative `KeySpecs` table. `CalculatorPanel.create` assembles the controller and the view from a single `NumberFormatter`. |

## Quality gates

`./mvnw verify` fails the build if any of these is not met:

- **Compiler warnings:** none are allowed (`-Xlint:all`, `failOnWarning`).
- **Build environment:** Maven Enforcer requires Java 21 or newer and Maven 3.9 or newer, pinned plugin versions and converging
  dependencies.
- **Coverage:** **100% instruction, branch, line and method coverage** (JaCoCo).
  - The one exception is `CalculatorApplication`. It only creates the `JFrame`, which a headless test JVM cannot do.
  - All window content lives in `CalculatorPanel`, which is fully tested.

The tests use JUnit 5, AssertJ and Mockito, and run headless (`java.awt.headless=true`), so they also run on CI servers
without a display. The UI tests run on the Event Dispatch Thread (the `@OnEdt` extension). Keyboard tests send real `KeyEvent`s
through Swing's key-binding resolution.

### Coverage reports

Every `./mvnw test` writes the HTML, XML and CSV coverage reports to `target/site/jacoco/`. For the full report, open
`target/site/jacoco/index.html`. For a summary per package on the console, run:

```shell
sh scripts/coverage-summary.sh
```

The GitHub Actions workflow (`.github/workflows/build.yml`) runs `./mvnw verify`. It publishes the same summary in the job
summary and uploads the HTML report as an artifact.

## Project layout

```
pom.xml                         Maven build and quality gates
mvnw, mvnw.cmd, .mvn/           Maven Wrapper
src/main/java/hu/training/calculator/
    CalculatorApplication.java  Entry point: creates the window
    core/ command/ controller/ ui/
src/test/java/...               Unit tests, mirroring the main packages
scripts/coverage-summary.sh     Coverage summary from the JaCoCo CSV report
.github/workflows/build.yml     CI build
```
