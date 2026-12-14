package com.contactpro.views;

import com.contactpro.models.ContactCategory;
import com.contactpro.models.ContactDto;
import com.contactpro.models.ContactType;

import java.io.PrintStream;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Scanner;

/**
 * A ContactView for the terminal.
 *
 * Input and output are passed in (a Scanner and a PrintStream) instead of
 * using System.in / System.out directly, so tests can feed it text and read
 * what it printed. The no-argument constructor uses the real console.
 *
 * If input runs out (e.g. Ctrl+D / Ctrl+Z, or the end of a piped file),
 * every prompt returns null, which the controller treats as "cancel" / "quit".
 */
public class ConsoleContactView implements ContactView {

    private static final String INDENT = "  ";
    private static final String CANCEL_COMMAND = "!cancel";

    private final Scanner in;
    private final PrintStream out;

    public ConsoleContactView() {
        this(new Scanner(System.in), System.out);
    }

    public ConsoleContactView(Scanner in, PrintStream out) {
        this.in = Objects.requireNonNull(in, "in must not be null");
        this.out = Objects.requireNonNull(out, "out must not be null");
    }

    /** Console-only extra (not part of ContactView): the title shown when the app starts. */
    public void showBanner() {
        String title = "C O N T A C T   P R O";
        out.println();
        out.println(INDENT + "╔" + "═".repeat(title.length() + 10) + "╗");
        out.println(INDENT + "║     " + title + "     ║");
        out.println(INDENT + "╚" + "═".repeat(title.length() + 10) + "╝");
    }

    // ---------------------------------------------------------------- Prompts

    @Override
    public MenuOption promptMenu() {
        out.println();
        out.println(INDENT + "1  List contacts");
        out.println(INDENT + "2  View a contact");
        out.println(INDENT + "3  Add a contact");
        out.println(INDENT + "4  Edit a contact");
        out.println(INDENT + "5  Delete a contact");
        out.println(INDENT + "Q  Quit");

        while (true) {
            String choice = ask("Choice: ");
            if (choice == null) {
                return null;
            }
            switch (choice.toUpperCase(Locale.ROOT)) {
                case "1": return MenuOption.LIST;
                case "2": return MenuOption.VIEW;
                case "3": return MenuOption.ADD;
                case "4": return MenuOption.EDIT;
                case "5": return MenuOption.DELETE;
                case "Q": return MenuOption.QUIT;
                default: out.println("Please choose 1-5 or Q.");
            }
        }
    }

    @Override
    public Integer promptContactId() {
        while (true) {
            String text = ask("Contact id (Enter to cancel): ");
            if (text == null || text.isEmpty()) {
                return null;
            }
            try {
                return Integer.parseInt(text);
            } catch (NumberFormatException e) {
                out.println("Please type a number.");
            }
        }
    }

    @Override
    public ContactDto promptNewContact() {
        out.println("New contact (leave the first name empty to cancel)");
        String firstName = ask("First name: ");
        if (firstName == null || firstName.isEmpty()) {
            return null;
        }
        try {
            return promptRemainingFields(null, firstName);
        } catch (InputCancelledException e) {
            return null;
        }
    }

    @Override
    public ContactDto promptNewContact(ContactDto initial) {
        if (initial == null) {
            return promptNewContact();
        }
        out.println("Fix the contact details (Enter keeps the value in [brackets], \"-\" clears it, \""
                + CANCEL_COMMAND + "\" cancels)");
        try {
            return promptRemainingFields(initial, edit("First name", initial.firstName()));
        } catch (InputCancelledException e) {
            return null;
        }
    }

    @Override
    public ContactDto promptContactChanges(ContactDto current) {
        out.println("Editing contact " + current.id()
                + " (Enter keeps the value in [brackets], \"-\" clears it, \"" + CANCEL_COMMAND + "\" cancels)");
        try {
            return promptRemainingFields(current, edit("First name", current.firstName()));
        } catch (InputCancelledException e) {
            return null;
        }
    }

    @Override
    public boolean confirmDelete(ContactDto contact) {
        String answer = ask("Delete " + fullName(contact) + " (#" + contact.id() + ")? (y/N): ");
        return answer != null && answer.equalsIgnoreCase("y");
    }

    // ---------------------------------------------------------------- Output

    @Override
    public void showContacts(List<ContactDto> contacts) {
        if (contacts.isEmpty()) {
            out.println("No contacts yet.");
            return;
        }
        String row = "%-4s %-25s %-28s %-15s %s%n";
        out.printf(row, "ID", "Name", "Email", "Phone", "Company");
        out.println("-".repeat(85));
        for (ContactDto c : contacts) {
            out.printf(row, c.id(), fullName(c), orEmpty(c.email()),
                    orEmpty(c.phoneNumber()), orEmpty(c.companyName()));
        }
    }

    @Override
    public void showContact(ContactDto c) {
        out.println();
        line("Id", c.id());
        line("Name", fullName(c));
        line("Email", c.email());
        line("Phone", c.phoneNumber());
        line("Job title", c.jobTitle());
        line("Company", c.companyName());
        line("Type", c.contactType());
        line("Category", c.contactCategory());
        line("Active", c.active() ? "yes" : "no");
        line("Notes", c.notes());
    }

    @Override
    public void showMessage(String message) {
        out.println(message);
    }

    @Override
    public void showError(String message) {
        out.println("Error: " + message);
    }

    @Override
    public void showGoodbye() {
        out.println("Goodbye!");
    }

    // ---------------------------------------------------------------- Helpers

    /**
     * Asks for every field after the first name. With current == null the
     * fields start empty (new contact); otherwise each shows its current value.
     */
    private ContactDto promptRemainingFields(ContactDto current, String firstName) {
        boolean isNew = current == null;
        return new ContactDto(
                isNew ? null : current.id(),
                firstName,
                field("Last name", isNew, isNew ? null : current.lastName()),
                field("Email", isNew, isNew ? null : current.email()),
                field("Phone", isNew, isNew ? null : current.phoneNumber()),
                field("Notes", isNew, isNew ? null : current.notes()),
                promptActive(isNew || current.active()),
                field("Job title", isNew, isNew ? null : current.jobTitle()),
                field("Company", isNew, isNew ? null : current.companyName()),
                promptEnum("Type", ContactType.class, isNew ? null : current.contactType()),
                promptEnum("Category", ContactCategory.class, isNew ? null : current.contactCategory()));
    }

    /** Asks for a text field: plain "Label: " for new contacts, "Label [current]: " for edits. */
    private String field(String label, boolean isNew, String current) {
        return isNew ? emptyToNull(askRequired(label + ": ")) : edit(label, current);
    }

    /** Shows "Label [current]: ". Enter keeps it, "-" clears it, "!cancel" cancels, anything else replaces it. */
    private String edit(String label, String current) {
        String text = askRequired(label + " [" + orEmpty(current) + "]: ");
        if (text.equalsIgnoreCase(CANCEL_COMMAND)) {
            throw new InputCancelledException();
        }
        if (text.isEmpty()) {
            return current;
        }
        return text.equals("-") ? null : text;
    }

    private boolean promptActive(boolean current) {
        while (true) {
            String text = askRequired("Active (y/n) [" + (current ? "y" : "n") + "]: ");
            if (text.equalsIgnoreCase(CANCEL_COMMAND)) {
                throw new InputCancelledException();
            }
            if (text.isEmpty()) {
                return current;
            }
            if (text.equalsIgnoreCase("y")) {
                return true;
            }
            if (text.equalsIgnoreCase("n")) {
                return false;
            }
            out.println("Please answer y or n.");
        }
    }

    /**
     * Asks for one of an enum's values, e.g. "Type (HOME/WORK)".
     * Generic, so the same method works for ContactType and ContactCategory.
     */
    private <E extends Enum<E>> E promptEnum(String label, Class<E> type, E current) {
        StringBuilder names = new StringBuilder();
        for (E value : type.getEnumConstants()) {
            names.append(names.isEmpty() ? "" : "/").append(value.name());
        }
        while (true) {
            String text = askRequired(label + " (" + names + ") [" + orEmpty(current) + "]: ");
            if (text.equalsIgnoreCase(CANCEL_COMMAND)) {
                throw new InputCancelledException();
            }
            if (text.isEmpty()) {
                return current;
            }
            if (text.equals("-")) {
                return null;
            }
            try {
                return Enum.valueOf(type, text.toUpperCase(Locale.ROOT));
            } catch (IllegalArgumentException e) {
                out.println("Please choose one of: " + names);
            }
        }
    }

    /** Prints the prompt and reads one trimmed line, aborting the form if input has ended. */
    private String askRequired(String prompt) {
        String text = ask(prompt);
        if (text == null) {
            throw new InputCancelledException();
        }
        return text;
    }

    /** Prints the prompt and reads one trimmed line, or null if input has ended. */
    private String ask(String prompt) {
        out.print(prompt);
        out.flush();
        if (!in.hasNextLine()) {
            out.println();
            return null;
        }
        return in.nextLine().trim();
    }

    private void line(String label, Object value) {
        out.printf("%-10s %s%n", label + ":", orEmpty(value));
    }

    private static String fullName(ContactDto c) {
        return (orEmpty(c.firstName()) + " " + orEmpty(c.lastName())).trim();
    }

    private static String orEmpty(Object value) {
        return value == null ? "" : value.toString();
    }

    private static String emptyToNull(String text) {
        return text == null || text.isEmpty() ? null : text;
    }

    private static final class InputCancelledException extends RuntimeException {
        private static final long serialVersionUID = 1L;
    }
}
