# Examples

One complete, runnable program per code example in the book, in the order of the book. Each one is
independent: no project, no build tool.

```
examples/
    chNN/                       book chapter
        sNN-short-name/         book section (s03-abstraction-object-and-class, s08-encapsulation, ...)
            Program.java        Java: the class with main comes FIRST in the file
            program.c           C
            contacts.txt        any data file the example reads
```

Running them:

```
java ContactApp.java                                   (Java 11 or later: compiles and runs)
gcc -std=c11 -Wall -o program.exe program.c            (C)
```

Conventions:

- Several examples in one section: `s08a-...`, `s08b-...`.
- The first line of each file says which section it belongs to and how to run it.
- An example that is wrong on purpose (it does not compile) ends in `-error` and carries the
  compiler's message in a comment.
- The code is exactly as printed in the book, including its Spanish comments and messages; the
  only addition is the first comment lines (section and how to run).

Each chapter folder has a README listing its sections and which examples are there so far.
