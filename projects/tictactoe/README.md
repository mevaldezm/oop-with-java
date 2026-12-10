# Tic-Tac-Toe: one game engine, three front ends

The same `GameEngine` runs behind three user interfaces. Each launcher only
chooses which `GameUI` implementation to use:

| Launcher        | GameUI      | Front end              |
|-----------------|-------------|------------------------|
| `TicAppConsole` | `ConsoleUI` | Terminal (text menu)   |
| `TicAppGui`     | `GuiUI`     | Desktop window (Swing) |
| `TicAppWeb`     | `WebUI`     | Browser (HTML + JS)    |

Every launcher accepts the same mode flags: `--ai` (vs Computer, the default for
GUI and web), `--host [port]` or `--join [host] [port]`.

## Class diagram

![Tic-Tac-Toe class diagram](docs/tic-class-diagram.png)

The diagram is drawn by `docs/UmlDiagram.java`. After changing the classes, update
it there and regenerate the image from the project folder:

```
java docs/UmlDiagram.java docs/tic-class-diagram.png
```

## Project structure

See [docs/infra.txt](docs/infra.txt) for the project tree, build and runtime
requirements, network ports and the web API.

## Languages

The console game is available in English and Spanish. It follows the computer's
language, or you can choose one with `-Dtictactoe.lang`:

```
mvn -q compile exec:java "-Dexec.mainClass=com.tictactoe.TicAppConsole" "-Dtictactoe.lang=es"
```

See [docs/i18n.txt](docs/i18n.txt) for how translation works and the homework exercises.

## Console

```
mvn -q compile exec:java "-Dexec.mainClass=com.tictactoe.TicAppConsole"
mvn -q compile exec:java "-Dexec.mainClass=com.tictactoe.TicAppConsole" "-Dexec.args=--ai"
```

## Desktop window (Swing)

Run these from the project folder (where `pom.xml` is).

Play against the computer:
```
mvn -q compile exec:java "-Dexec.mainClass=com.tictactoe.TicAppGui"
```

Play against another player over the network:
```
# Host (plays X, goes first)
mvn -q compile exec:java "-Dexec.mainClass=com.tictactoe.TicAppGui" "-Dexec.args=--host 5000"

# Join (plays O)
mvn -q compile exec:java "-Dexec.mainClass=com.tictactoe.TicAppGui" "-Dexec.args=--join localhost 5000"
```
When joining from another computer, replace `localhost` with the host computer's IP address.

Shorter form, through the default launcher:
```
mvn -q compile exec:java "-Dexec.args=--gui"
```

## Browser

```
mvn -q compile exec:java "-Dexec.mainClass=com.tictactoe.TicAppWeb"
```
Then open http://localhost:8080/ (change the port with `-Dweb.port=...`).
The page lives in `src/main/resources/static`.

## Two players over the network

Any front end can host or join, and they can be mixed (e.g. GUI host vs console client).

```
# Terminal 1 (Host - plays X, goes first)
mvn -q compile exec:java "-Dexec.mainClass=com.tictactoe.TicAppGui" "-Dexec.args=--host 5000"

# Terminal 2 (Client - plays O, goes second)
mvn -q exec:java "-Dexec.mainClass=com.tictactoe.TicAppConsole" "-Dexec.args=--join localhost 5000"
```

## Shortcut

`TicApp` (the default main class) picks a front end from its first flag:
`--gui`, `--web`, or none for the console.

```
mvn -q compile exec:java "-Dexec.args=--gui"
mvn -q compile exec:java "-Dexec.args=--web --host 5000"
```
