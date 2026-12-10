# Stage 1: the array

The address book of Chapter 2: the contacts live in a fixed-size array with `count` (capacity 5, so
the limit shows quickly). Three sample contacts are loaded at start; changes are lost on exit.

```
mvn -q compile exec:java
```
