# Stage 5: the repository (draft)

`AddressBook` keeps its contacts through the `ContactRepository` interface (section 20 of the book),
with two implementations: `InMemoryContactRepository` and `TextFileContactRepository`
(`contacts.txt`, one contact per line: `firstName;lastName;phone`). The storage is chosen in one line
of `BookStoreApp`; nothing else knows which one is used.

```
mvn -q compile exec:java                          # contacts saved in contacts.txt
mvn -q compile exec:java '-Dexec.args=--memory'   # in memory only
```

Draft: written ahead of the book text; review it when the book reaches section 20.
