# Installation and startup

## System requirements

| Component | Requirement |
|---|---|
| Operating system | Any operating system with a graphical interface that runs Java (Windows, macOS, Linux). The program follows the look of Windows 11, so it looks best there. |
| Java | Java 21 or newer runtime (JRE or JDK). |
| Screen | At least 320 × 470 pixels of free space for the window. |
| Font | The program uses the Windows *Segoe UI Variable* or *Segoe UI* font. If neither is available, it uses the system's default font. |

The program needs no installation. It does not write to the registry and does not create any files on the computer.

### Checking Java

Open a command prompt (on Windows, for example, the **Command Prompt** or **Terminal** app) and type:

```shell
java -version
```

If the first line of the output shows a major version of at least `21` (for example `openjdk version "21.0.5"`), the
computer can run the program. If the command is not recognized, or it reports an older version, install a Java 21 or
newer runtime (for example the Eclipse Temurin distribution).

## Getting the program

The program consists of a single executable file:

```text
calculator-1.0.0-SNAPSHOT.jar
```

This file is usually provided by the system administrator or the developer. If the source code is available, the file
can be built in the source code folder with the following command (see also
[Appendix A](../appendices/a-technical-specifications.md)):

```shell
mvnw.cmd package        # Windows
./mvnw package          # macOS and Linux
```

The finished file is placed in the `target` subfolder.

## Starting the program

### Starting with a double click

If `.jar` files are associated with Java on the computer, double-click the `calculator-1.0.0-SNAPSHOT.jar` file.

### Starting from the command line

Go to the folder that contains the file, and run the following command:

```shell
java -jar calculator-1.0.0-SNAPSHOT.jar
```

### Starting from the source code

In a development environment, the program can also be started directly from the source code:

```shell
mvnw.cmd compile exec:java      # Windows
./mvnw compile exec:java        # macOS and Linux
```

> **Note:** On first use, the Maven Wrapper downloads the tools needed to build the program. This needs an internet
> connection and can take a few minutes.

## The window

After startup, the window titled **Calculator** appears with the start screen. The display shows `0`.

![The program right after startup](../images/start-screen.png)

The window can be moved, minimized and closed as usual. The window can also be **enlarged**: the keys then grow in
proportion. It cannot be made smaller than its initial size, so the keys always stay readable.

## Exiting

To exit the program, use the close button (×) in the top right corner of the window, or press
<kbd>Alt</kbd>+<kbd>F4</kbd>.

> **Important:** The program **saves nothing** on exit. The values stored in memory, the history and the undo steps
> are lost when the program is closed. If you need a result later, write it down before you exit.
