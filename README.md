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

## Console

```
mvn -q compile exec:java "-Dexec.mainClass=com.tictactoe.TicAppConsole"
mvn -q compile exec:java "-Dexec.mainClass=com.tictactoe.TicAppConsole" "-Dexec.args=--ai"
```

## Desktop window (Swing)

```
mvn -q compile exec:java "-Dexec.mainClass=com.tictactoe.TicAppGui"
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
