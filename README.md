# Calculator

## Proof of concept

This project is a Claude Code proof of concept.

- **Input:** a screenshot of a calculator program and the prompt shown in [The original prompt](#the-original-prompt).
  Nothing else was provided.
- **Method:** clean-room implementation. No source code, specification or design documents of the original were used.
- **Design:** Claude Code made every architectural decision on its own.
- **Design patterns:** Gang of Four patterns wherever they fit. Undo/redo is built on the **Command** pattern, together
  with **Memento** snapshots (see [Design patterns](#design-patterns)).
- **Time:** 1 hour in total. Dictating the prompt into a microphone and all other human involvement took only 5–10 minutes.
- **Cost:** USD 27.30 in API usage.

## The original prompt

The whole project was started by a single prompt, dictated into a microphone and given together with the screenshot:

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

## Equivalent human effort (COCOMO)

The table shows how much work the delivered project would take a human team, estimated statically from its size.
The measurement was taken at commit `def91f2`.

| Part | Scope | Size | Effort (engineer-days) |
|---|---|---|---:|
| **Production code** | `src/main/java`, 58 files | 2,636 lines of code (plus 1,670 comment and 577 blank lines) | **126.2** |
| **Test code** | `src/test/java`, 43 files | 3,722 lines of code (plus 36 comment and 964 blank lines) | **181.3** |
| **Documentation** | 16 Markdown files: the 14 chapters and appendices of the user manual and 2 READMEs | 6,917 words ≈ 27.7 pages, 10 screenshots, 263 table lines | **10.4 – 17.3** (midpoint 13.8) |
| Documentation tooling | PDF build, screenshot capture, manual manifest: 5 files | 768 lines of code | 34.6 |
| Build and CI | `pom.xml`, CI workflow, Maven Wrapper settings, coverage script: 4 files | 310 lines of code | 13.3 |
| All code as one project | Every row above except the documentation | 7,436 lines of code | 374.9 |

For comparison, the project was built in 1 hour, with 5–10 minutes of human time.

### Measurement method

**Scope.** Only files tracked by git are measured.
- Generated files are excluded: `mvnw`, `mvnw.cmd` (Maven Wrapper) and `package-lock.json`.
- Binary files (the PNG screenshots) and dotfiles (`.editorconfig`, `.gitattributes`, `.gitignore`) are not counted.
- Files are grouped by path:
  - `src/main` is production code;
  - `src/test` is test code;
  - `docs/tools` and the manual manifest (`docs/kezikonyv/kezikonyv.json` at that commit, now
    `docs/user-guide/user-guide.json`) are documentation tooling;
  - the remaining Markdown files are documentation;
  - everything else is build and CI.

**Line classification.** Every physical line of a source file falls into exactly one class:
- **code:** the line contains at least one character outside a comment;
- **comment:** the line contains only a comment, or lies inside a block comment;
- **blank:** the line contains only whitespace.

Comment markers inside string literals, including Java text blocks, are not treated as comments. This is the same
definition the static counters `cloc` and `scc` use. Effort is computed from code lines only, so Javadoc and blank lines add
no effort.

**Effort of code.** Code effort uses Basic COCOMO in organic mode (Boehm, *Software Engineering Economics*, 1981). This is
the model `scc` applies by default:

```
Effort [person-months] = 2.4 × KSLOC ^ 1.05
1 person-month = 152 hours = 19 engineer-days of 8 hours
```

KSLOC is thousands of lines of code. For the production code, for example: 2.4 × 2.636 ^ 1.05 = 6.64 person-months, which is
6.64 × 19 = 126.2 engineer-days.

Each row is estimated on its own. Because the exponent is greater than 1, the rows add up to less (355.4 engineer-days) than
the whole code base estimated as one project (374.9 engineer-days).

**Effort of documentation.** COCOMO does not apply to prose, so the documentation is sized in pages:
- words are counted in the Markdown files, outside fenced code blocks;
- 250 words make one page;
- effort follows the commonly cited industry benchmark of 3–5 hours per finished page of new technical documentation;
- result: 6,917 words ÷ 250 = 27.7 pages, and 27.7 pages × 3–5 hours ÷ 8 = 10.4–17.3 engineer-days.

**Cross-check.** The totals were checked against two independent counts:
- `wc -l` gives 4,883 physical lines for `src/main` and 4,722 for `src/test`, which equal code + comment + blank for each.
- A `grep` filter that keeps the non-blank Java lines not starting with `//`, `/*` or `*` gives exactly 2,636 and 3,722 lines.

**Limitations.**
- The figures are the effort a human team would need. They are not the time actually spent.
- COCOMO gives every code line the same weight. Test code is repetitive and quicker to write per line, so the test effort is
  probably overestimated.
- The documentation figure rests on the per-page benchmark, so it is an estimate, not a measurement.

## About the application

A desktop calculator in Java 21 and Swing, modelled on the calculator in the reference screenshot (*Standard* mode).
It has memory, history, undo/redo and keyboard support.

<p align="center">
  <img src="docs/user-guide/images/result.png" alt="The calculator after computing 1,234.5 + 678" width="300">
  &nbsp;&nbsp;
  <img src="docs/user-guide/images/history.png" alt="The calculator with the history flyout open" width="300">
</p>
<p align="center"><em>Left: a finished calculation. Right: the history flyout. Separators follow the regional settings (here US English).</em></p>

The user guide is available as a PDF: [docs/Calculator-User-Guide.pdf](docs/Calculator-User-Guide.pdf).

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

## Key symbols and icons

All artwork of the user interface is original: Claude Code designed it autonomously as vector graphics written in
code, in [`IconShape`](src/main/java/hu/training/calculator/ui/IconShape.java),
[`AppIcon`](src/main/java/hu/training/calculator/ui/AppIcon.java) and
[`FormulaIcon`](src/main/java/hu/training/calculator/ui/FormulaIcon.java). No image files exist; every icon is drawn at
run time, so it stays sharp at any window size.

No third-party images, icon sets or fonts are used or bundled. The packaged jar contains only the project's own
classes, and the application has no runtime dependencies.

- **Vector glyphs:** the operator signs (`÷ × − + =`), the backspace key (⌫), the menu (☰), the history clock, the
  keep-on-top button, the trash can and the chevron of `M∨` are line drawings on a 16 × 16 grid. They are defined in the
  project's own source code (`IconShape`) and painted with Java 2D. The window icon is drawn the same way (`AppIcon`).
- **Formula labels:** `¹⁄ₓ`, `x²`, `²√x` and `+/−` are composed by `FormulaIcon` from standard Unicode characters:
  digits, `x`, `+`, `/`, `⁄` (U+2044 fraction slash), `√` (U+221A square root) and `−` (U+2212 minus sign). Some of
  them are raised, lowered or set in italics.
- **Fonts:** all text is drawn with fonts already installed on the computer: Segoe UI when it is available, otherwise
  Java's logical `SansSerif` font. The italic `x` uses Java's logical `Serif` font. The program refers to these fonts by
  name only and does not redistribute them.

As a result, no third-party licence applies to the key symbols and icons.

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
docs/Calculator-User-Guide.pdf  User guide (PDF)
docs/user-guide/               User guide sources: Markdown chapters and screenshots
docs/tools/                    PDF build and screenshot tools (see docs/README.md)
```
