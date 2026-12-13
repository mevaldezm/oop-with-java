# Contacts in C: array and linked list

The contact program from Chapter 1 of the book, in two versions with **the same menu, the same
functions and the same `contacts.txt` file**:

| Folder | How it keeps the contacts | Limit |
|---|---|---|
| `array/` | A fixed array `contacts[MAX_CONTACTS]` and `num_elems`, the next free position (the program in the book) | 1000 contacts |
| `linked-list/` | A linked list: each contact is a node created with `malloc` and joined to the next one with `next` | None: it grows as needed |

Compare the two `contact.c` files: the functions have the same names and parameters; only the way the
contacts are stored and walked through changes. In the linked list, each removed node is also released
with `free`, and `free_contacts()` releases the whole list at the end.

## Build and run

The programs use Microsoft's safe functions (`strcpy_s`, `fopen_s`, `scanf_s`, `fscanf_s`), so they
build on Windows with either of these compilers. From the folder of the version:

```
gcc -std=c11 -Wall -Wextra -o contact.exe contact.c     (MinGW, for example the one bundled with CLion)
cl /W4 contact.c                                         (Visual Studio: Developer Command Prompt)
contact.exe
```

## Using it

On start the program loads `contacts.txt` (one contact per line: `first-name last-name phone`, no spaces
inside each value) and saves it on `exit`. The menu's actions:

| Action | What it does |
|---|---|
| `add` | Adds a contact (array: at the next free position; list: at the end) |
| `update` | Changes the contact at a position (0 is the first) |
| `remove` | Removes the contact at a position |
| `search` | Shows the contacts with that first or last name |
| `print` | Shows all contacts |
| `save` / `load` | Saves or reloads `contacts.txt` |
| `exit` | Saves and quits |

## Suggested exercises

1. Add 11 contacts in each version. What happens in `array/`? And in `linked-list/`?
2. In `linked-list/`, `add_contact` walks the whole list to reach its end. Add a `tail` pointer to the
   last node so adding does not have to walk it.
3. Make `search` find names regardless of upper and lower case.
4. Keep the list sorted by last name: insert each contact in its place instead of at the end.
