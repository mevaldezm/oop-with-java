# ContactPro: a contact manager built in layers (MVC)

ContactPro keeps a list of contacts (add, list, view, edit, delete), either in
the terminal or in a desktop window. The program is small on purpose: the point is **how the code is
organised**, not what it does. Each layer has one job, and layers talk to each
other only through interfaces.

The design follows **MVC (Model–View–Controller)**. MVC is a step beyond the
basics of object-oriented programming, but it is built entirely from the basics:
classes, interfaces, inheritance, encapsulation and polymorphism.

## Running it

Requires Java 21 or later. Run these from the project folder (where `pom.xml` is):

Terminal:
```
mvn -q compile exec:java
```

Desktop window (Swing):
```
mvn -q compile exec:java "-Dexec.args=--gui"
```

Both front ends use exactly the same controller, service and repository; only
the view is different.

No Maven installed? Use the wrapper instead: `./mvnw` (or `mvnw.cmd` on
Windows) in place of `mvn`. You can also run `ContactProApplication` from your IDE.

Run the tests:

```
mvn test
```

## The layers at a glance

```
 ┌──────────────────────┐   asks / shows    ┌──────────────────────┐
 │  View                │ ◄───────────────► │  Controller          │
 │  ContactView         │                   │  ContactController   │
 │  ConsoleContactView  │                   └──────────┬───────────┘
 │  SwingContactView    │                              │
 └──────────────────────┘                              │ calls
                                                       ▼
                                  ┌────────────────────────────────────┐
                                  │  Model                             │
                                  │  ContactService      (rules)       │
                                  │      │                             │
                                  │      ▼                             │
                                  │  ContactRepository   (storage)     │
                                  │  InMemoryContactRepository         │
                                  │      │                             │
                                  │      ▼                             │
                                  │  Person ◄── Contact  (data)        │
                                  └────────────────────────────────────┘
```

Arrows point in the direction of **who knows about whom**. The model never
knows about the controller or the view, and the controller never knows *which*
view or *which* storage it is using.

| Layer | Package | Classes | Its one job |
|---|---|---|---|
| Model: data | `models` | `Person`, `Contact`, `ContactType`, `ContactCategory`, `ContactDto` | Describe what a contact *is* |
| Model: storage | `repositories` | `Repository<T, ID>`, `ContactRepository`, `InMemoryContactRepository` | Keep contacts and find them again |
| Model: rules | `services` | `ContactService`, `ContactMapper`, `ContactNotFoundException` | Decide what is allowed (validation, not-found errors) |
| Controller | `controllers` | `ContactController` | Decide *what happens next* |
| View | `views` | `ContactView`, `ConsoleContactView`, `SwingContactView` (+ `ContactFormPanel`, `ContactTableModel`), `MenuOption` | Talk to the user: ask and show |
| Wiring | (root) | `ContactProApplication` | Pick the concrete classes and start |

## Each layer in detail

### Model: the data (`models`)

- **`Person`** is an `abstract` class: there is no such thing as "just a person"
  in this app, only kinds of person. It holds what every person has (name,
  email, address, ...). Its fields are `private` and reached through getters and
  setters (**encapsulation**).
- **`Contact` extends `Person`** (**inheritance**) and adds what only a contact
  has: job title, company, type and category.
- **`ContactType`** and **`ContactCategory`** are `enum`s: a fixed set of
  allowed values instead of free text, so `"WROK"` can never be stored.
- **`ContactDto`** is a `record`: a read-only "snapshot" of a contact used to
  move data between layers. Changing a DTO never changes the stored contact.

The **id** is not chosen by the model. A new `Contact` has no id (`null`) until
it is saved; the repository assigns one (see below). `assignId` can only be
called once, so an id can never change afterwards.

### Model: storage (`repositories`)

- **`Repository<T, ID>`** is a **generic interface**: the operations any storage
  must offer (`save`, `findById`, `findAll`, `existsById`, `deleteById`, `count`),
  for any entity type `T` with an id of type `ID`.
- **`ContactRepository`** is that interface for contacts. Contact-only queries
  (for example `findByEmail`) would be added here.
- **`InMemoryContactRepository`** is one implementation: contacts live in a
  `Map` while the program runs, and ids come from a counter it owns. A database
  version would implement the same interface and let the database pick ids.

### Model: business rules (`services`)

**`ContactService`** is where the rules live:

- first and last name are required; an email, if given, must look like one;
- updating or deleting an id that does not exist throws `ContactNotFoundException`.

It accepts and returns only `ContactDto`s, so nothing outside the model ever
holds a stored `Contact`. **`ContactMapper`** converts between the two.

### Controller (`controllers`)

**`ContactController`** connects the view and the model. For every action it:

1. asks the view for input (`view.promptNewContact()`, `view.promptContactId()`, ...),
2. asks the service to do the work (`service.create(...)`, `service.delete(...)`),
3. tells the view what to show (`view.showMessage(...)`, `view.showError(...)`).

It never prints, never reads the keyboard and never stores anything itself.

### View (`views`)

- **`ContactView`** is an **interface**: everything the controller needs from a
  user interface. `prompt...` methods ask for something (returning `null` means
  "cancelled"); `show...` methods only display.
- **`ConsoleContactView`** implements it for the terminal: a numbered menu and
  one question per field.
- **`SwingContactView`** implements it for a desktop window: a table of
  contacts, buttons for each action and a form dialog. It is helped by
  `ContactFormPanel` (the form) and `ContactTableModel` (feeds the table).
  Before building the window it switches Swing to the operating system's
  **native look and feel**
  (`UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName())`), so
  it looks like a normal Windows, macOS or Linux app instead of Swing's default
  "Metal" style. If that fails, Swing keeps its default look.
  The window icon (a person on a blue square, instead of Java's coffee cup) is
  drawn in code with Java 2D by `ContactIcon`, so no image file is needed.
- **`MenuOption`** lists the menu actions without saying how they are shown
  (numbers in the console, buttons in the window).

The controller cannot tell the two views apart. A third front end (a web page,
for example) would be one more class implementing `ContactView`.

#### How the Swing view works with a controller that waits

`ContactController.start()` is a loop that *waits* for the next choice
(`view.promptMenu()`). A console waits for a line of text; a window has no
"next line", only clicks that arrive whenever the user wants. Two threads solve
this, as in the Tic-Tac-Toe project:

- the controller runs on the **main thread** and blocks inside `promptMenu()`;
- Swing handles clicks on its own **event dispatch thread** (EDT). A button's
  listener puts a `MenuOption` into a `BlockingQueue`, and `promptMenu()` takes
  it out.

Swing components may only be touched on the EDT, so every `SwingContactView`
method hands its work over with `runOnEdt` / `callOnEdt`.

One difference is handled inside the view only: a window should always show the
current list, so after a change (and at start-up) `SwingContactView.promptMenu()`
answers `LIST` by itself. The controller is unchanged.

### Wiring (`ContactProApplication`)

`main` is the **only** place that names concrete classes:

```java
ContactRepository repository = new InMemoryContactRepository();
ContactService service = new ContactService(repository);
ContactView view = gui ? new SwingContactView() : createConsoleView();
ContactController controller = new ContactController(service, view);
controller.start();
```

The `view` variable is declared as the interface `ContactView`, so the line
after it does not care which front end was picked.

Each object receives what it needs through its constructor instead of creating
it itself. This is called **dependency injection**, and it is what makes the
layers swappable and testable.

## Following one action: "Add a contact"

1. `ContactController.start()` calls `view.promptMenu()`. The console prints the
   menu; the user types `3`; the view returns `MenuOption.ADD`.
2. The controller calls `view.promptNewContact()`. The console asks for each
   field and returns a `ContactDto` (with no id).
3. The controller calls `service.create(dto)`. The service validates the data,
   turns the DTO into a new `Contact` and calls `repository.save(contact)`.
4. The repository sees the contact is new, assigns the next id and stores it.
5. The service returns a `ContactDto` with the new id. The controller calls
   `view.showMessage("Contact 1 added.")`.

If validation fails in step 3, the service throws `IllegalArgumentException`,
the controller catches it and calls `view.showError(...)`. The rule lives in one
place (the service), whatever the UI is.

## OOP concepts you can find in the code

| Concept | Where |
|---|---|
| Encapsulation | Private fields with getters/setters in `Person`; `assignId` allows only one assignment |
| Abstraction | `abstract class Person`; the `ContactView` and `Repository` interfaces |
| Inheritance | `Contact extends Person`; `ContactRepository extends Repository` |
| Polymorphism | The controller calls `ContactView` methods; at runtime they run `ConsoleContactView` or `SwingContactView` code (or the fake view in tests) |
| Generics | `Repository<T, ID>`; `promptEnum` in `ConsoleContactView` and `enumChoice` in `ContactFormPanel` work for any enum |
| Immutability | `ContactDto` is a `record`; `Contact` ids cannot change once assigned |
| Dependency injection | Constructors of `ContactService`, `ContactController`, `ConsoleContactView` |
| Inheritance from a library | `ContactFormPanel extends JPanel`, `ContactTableModel extends AbstractTableModel` |
| Exceptions | `ContactNotFoundException` and `IllegalArgumentException` turned into messages by the controller |

## Tests

Each layer is tested on its own (`src/test/java`):

- `InMemoryContactRepositoryTests`: storage and id assignment.
- `ContactServiceTests`: validation and create/update/delete rules.
- `ContactControllerTests`: the controller with **`ScriptedContactView`**, a fake
  view that answers from a prepared list and records what it was asked to show.
  No keyboard or screen is needed, which only works because the controller
  depends on the `ContactView` interface.
- `ConsoleContactViewTests`: the console view, fed text through a `Scanner` and
  checked through a `PrintStream`.
- `SwingHelpersTests`: the Swing form and table model, which need no window on
  screen. The window itself is checked by running the app.

## Ideas for exercises

1. Add `findByEmail` to `ContactRepository`, implement it in
   `InMemoryContactRepository`, and make `ContactService` reject duplicate emails.
2. Add a "search by name" menu option: a new `MenuOption`, a controller method,
   and a service method. Which classes do *not* need to change?
3. Write a `FileContactRepository` that saves contacts to a file, and switch to
   it by changing one line in `ContactProApplication`.
4. Add a "Search" box to the Swing window. Does `ContactView` need a new
   method, or can it reuse an existing one?
5. Bring back `Customer extends Person` with its own repository and service.
