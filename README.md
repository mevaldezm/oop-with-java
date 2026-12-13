# oop-with-java

Code for the book **Programación orientada a objetos con Java: Del Código a los Objetos**
(English edition: *Object-Oriented Programming with Java: From Code to Objects*).

Every example in the book can be run from here. Write the code yourself first: programming is
learned like math, by hand. Use this repository to check your work and to compare versions.

## What is here

```
oop-with-java/
    examples/          one runnable program per book example, by chapter and section
        ch01/ ... ch06/
    projects/
        contacts-c/    the Chapter 1 contact program in C: array/ and linked-list/
        bookstore/     the BookStore contact app in Java, one folder per stage
        tictactoe/     the Chapter 6 capstone project (added with its own history)
        contactpro/    a contact manager built in MVC layers, console and Swing (added with its own history)
    docs/              how to create, build and run Java projects with Maven
```

| Book | Folder |
|---|---|
| Chapter 1: Fundamentals and Context | `examples/ch01`, `projects/contacts-c` |
| Chapters 2-5 | `examples/ch02` ... `examples/ch05`, `projects/bookstore` |
| Chapter 6: Capstone Project, Tic-Tac-Toe | `projects/tictactoe` |

## What you need

- Java 21 or later, and Maven, for the Java projects: see `docs/maven-java-projects.md`.
- A C compiler for the C programs (MinGW gcc or Visual Studio): see `projects/contacts-c/README.md`.
- Any editor. VS Code is recommended; opening this folder in it offers the Java extensions and keeps
  the AI assistants off while you learn (`.vscode/`).

## Running things

| What | How |
|---|---|
| A single-file Java example | `cd examples/ch02/s11-class-members` then `java ContactApp.java` |
| A C example | `gcc -std=c11 -Wall -o program.exe linked-list-global.c` then `program.exe` |
| A Java project (Maven) | `cd projects/bookstore/stage-1-array` then `mvn -q compile exec:java` |

## License

The code in this repository is released under the [MIT License](LICENSE): you may use, copy and adapt
it, keeping the copyright notice. The book's text is not part of this repository and is not covered
by this license.
