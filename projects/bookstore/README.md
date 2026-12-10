# BookStore: El Come Libro

The running project of the book: the customer and contact application of the bookstore
**El Come Libro** (the book's business case). It grows stage by stage, from a fixed array to a
repository behind an interface.

Each stage is a complete, runnable Maven project. Compare two stages side by side to see what
changed and why: `Contact` and `ConsoleUI` barely change; only how `AddressBook` keeps its contacts
does. That is encapsulation at work.

| Stage | How contacts are kept | Its limit (the reason for the next stage) | Book | Status |
|---|---|---|---|---|
| [`stage-1-array`](stage-1-array) | Fixed-size array + `count` | Fills up (5 contacts); every search walks the whole array | Ch. 2 | ready |
| [`stage-2-linked-list`](stage-2-linked-list) | Our own growable list (nodes) | Works, but we write and debug all of it ourselves | Sec. 19 | to do |
| [`stage-3-arraylist`](stage-3-arraylist) | `ArrayList` | Finding one contact still means walking the list | Sec. 11, 22 | to do |
| [`stage-4-map`](stage-4-map) | Our own small dictionary, then `HashMap` | Fast lookup, but contacts vanish when the program ends | Sec. 22 | to do |
| [`stage-5-repository`](stage-5-repository) | `ContactRepository` interface: in memory or in `contacts.txt` | (none: the storage changes without touching `AddressBook`) | Sec. 20 | draft |

Optional, later: SQLite behind the same interface ("to go further", needs the sqlite-jdbc library).

Note: in the book, interfaces (section 20) come before generics (section 22), so stage 5 may come
before stage 4.

## Run a stage

Requires Java 21+ and Maven.

```
cd stage-1-array
mvn -q compile exec:java
```

Stage 5 also accepts `--memory` to keep the contacts in memory only:
`mvn -q compile exec:java '-Dexec.args=--memory'` (in PowerShell keep the quotes).
