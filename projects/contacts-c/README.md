# Contacts in C: array and linked list

The contact program from Chapter 1 of the book, in two versions with **the same menu, the same
functions and the same `contacts.txt` file**:

| Folder | How it keeps the contacts | Limit |
|---|---|---|
| `array/` | A fixed array `contacts[MAX_CONTACTS]` and `num_elems`, the next free position (the program in the book) | 1000 contacts |
| `linked-list/` | A linked list: each contact is a node created with `malloc` and joined to the next one with `next` | None: it grows as needed |

Compare the two `contact.c` files: the functions have the same names and do the same work; only the way
the contacts are stored and walked through changes. `search_contact_range` shows the difference best: the
array version returns a new array that grows with `realloc`, while the list version adds copies of the
matches after a header node that the caller passes in (if `list.next` stays `NULL`, nothing matched). In
the linked list, each removed node is also released with `free`, and `free_contacts()` releases the whole
list at the end.

## Build and run

The programs are standard C11, so they build on Linux, macOS and Windows. The widths in the input
formats (`%24s` for a 25-character array) keep `scanf` and `fscanf` from writing past the arrays, and
each value's length is checked before `strcpy` copies it. From the folder of the version:

```
gcc -Wall -Wextra -o contact contact.c                     (Linux, macOS; MinGW on Windows)
./contact
cl /W4 /D_CRT_SECURE_NO_WARNINGS contact.c                (Visual Studio: Developer Command Prompt)
contact.exe
```

Without `/D_CRT_SECURE_NO_WARNINGS`, Visual Studio warns that `strcpy`, `fopen` and `scanf` are
"unsafe" and suggests its own `_s` versions; those exist only in Microsoft's library.

## Using it

On start the program loads `contacts.txt` (one contact per line: `first-name last-name phone`, no spaces
inside each value) and saves it on `exit`. The menu's actions:

| Action | What it does |
|---|---|
| `add` | Adds a contact (array: at the next free position; list: at the end); a repeated phone is rejected |
| `update` | Changes the contact at a position (0 is the first) |
| `remove` | Removes the contact at a position |
| `search` | Shows every contact with that phone, first or last name |
| `find` | Shows the position of the first contact with that phone, first or last name |
| `phone` | Shows the position of the contact with that phone |
| `print` | Shows all contacts |
| `save` / `load` | Saves or reloads `contacts.txt` |
| `exit` | Saves and quits |

## Suggested exercises

1. In `array/`, set `MAX_CONTACTS` to 10 and add 11 contacts. What happens? And in `linked-list/`?
2. In `linked-list/`, `add_contact` walks the whole list to reach its end. Add a `tail` pointer to the
   last node so adding does not have to walk it.
3. Make `search` find names regardless of upper and lower case.
4. Keep the list sorted by last name: insert each contact in its place instead of at the end.
5. Add a contact whose first name is longer than 24 letters. `scanf("%24s", ...)` keeps only the
   first 24, and the rest is read as the last name, so the "First name is too long" check never
   runs. Write a `read_line(char *buffer, int size)` function that reads a whole line with
   `fgets(buffer, size, stdin)`, removes the `'\n'` at its end, and reports an error when there is
   no `'\n'` because the line did not fit (then skip the rest of the line with `getchar` until
   `'\n'`). Use it for every value the menu reads.
6. Watch the array in `search_contact_range` grow. In `array/`, add a line right after
   `capacity *= 2;`:

   ```c
   printf("(growing the result array to %d places)\n", capacity);
   ```

   Add nine contacts with the same last name and `search` for it. With `MIN_RANGE` 4, the message
   should appear twice (8 places, then 16). How many times would it appear with `MIN_RANGE` 1? Why is
   doubling better than adding one place each time?
