package com.contactpro.views;

import com.contactpro.models.ContactCategory;
import com.contactpro.models.ContactDto;
import com.contactpro.models.ContactType;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

class ConsoleContactViewTests {

    private final ByteArrayOutputStream output = new ByteArrayOutputStream();

    /** A view that reads the given lines as if the user typed them. */
    private ConsoleContactView viewWithInput(String... lines) {
        String typed = lines.length == 0 ? "" : String.join("\n", lines) + "\n";
        return new ConsoleContactView(new Scanner(typed),
                new PrintStream(output, true, StandardCharsets.UTF_8));
    }

    private String printed() {
        return output.toString(StandardCharsets.UTF_8);
    }

    private static ContactDto ana() {
        return new ContactDto(1, "Ana", "Perez", "ana@example.com", "555-0001", null,
                true, "Engineer", "Acme", ContactType.WORK, ContactCategory.CUSTOMER);
    }

    @Test
    void menuMapsChoicesAndRetriesInvalidInput() {
        ConsoleContactView view = viewWithInput("x", "3", "q");

        assertEquals(MenuOption.ADD, view.promptMenu());
        assertEquals(MenuOption.QUIT, view.promptMenu());
        assertTrue(printed().contains("Please choose 1-5 or Q."));
    }

    @Test
    void menuReturnsNullWhenInputEnds() {
        assertNull(viewWithInput().promptMenu());
    }

    @Test
    void contactIdRetriesUntilNumberAndEmptyCancels() {
        ConsoleContactView view = viewWithInput("abc", "7", "");

        assertEquals(7, view.promptContactId());
        assertNull(view.promptContactId());
        assertTrue(printed().contains("Please type a number."));
    }

    @Test
    void newContactReadsAllFields() {
        ConsoleContactView view = viewWithInput(
                "Ana", "Perez", "ana@example.com", "555-0001",
                "",                                        // notes
                "",                                        // active: keep default (y)
                "Engineer", "Acme",
                "bogus", "work",                           // invalid type, then valid
                "customer");

        ContactDto dto = view.promptNewContact();

        assertEquals(new ContactDto(null, "Ana", "Perez", "ana@example.com", "555-0001", null,
                true, "Engineer", "Acme", ContactType.WORK, ContactCategory.CUSTOMER), dto);
        assertTrue(printed().contains("Please choose one of: HOME/WORK"));
    }

    @Test
    void emptyFirstNameCancelsNewContact() {
        assertNull(viewWithInput("").promptNewContact());
    }

    @Test
    void editKeepsClearsOrReplacesValues() {
        ConsoleContactView view = viewWithInput(
                "",                 // first name: keep
                "Perez Diaz",       // last name: replace
                "-",                // email: clear
                "", "",             // phone, notes: keep
                "n",                // active: no
                "", "", "", "");    // job, company, type, category: keep

        ContactDto edited = view.promptContactChanges(ana());

        assertEquals("Ana", edited.firstName());
        assertEquals("Perez Diaz", edited.lastName());
        assertNull(edited.email());
        assertEquals("555-0001", edited.phoneNumber());
        assertFalse(edited.active());
        assertEquals(ContactType.WORK, edited.contactType());
        assertTrue(printed().contains("Last name [Perez]: "));
    }

    @Test
    void confirmDeleteOnlyOnYes() {
        ConsoleContactView view = viewWithInput("y", "n", "");

        assertTrue(view.confirmDelete(ana()));
        assertFalse(view.confirmDelete(ana()));
        assertFalse(view.confirmDelete(ana()));
    }

    @Test
    void showContactsPrintsTableOrEmptyMessage() {
        ConsoleContactView view = viewWithInput();

        view.showContacts(List.of());
        view.showContacts(List.of(ana()));

        String text = printed();
        assertTrue(text.contains("No contacts yet."));
        assertTrue(text.contains("Ana Perez"));
        assertTrue(text.contains("ana@example.com"));
    }

    @Test
    void showErrorIsPrefixed() {
        ConsoleContactView view = viewWithInput();

        view.showError("lastName is required");

        assertTrue(printed().contains("Error: lastName is required"));
    }

    @Test
    void eofMidNewContactCancelsInsteadOfReturningPartialContact() {
        ConsoleContactView view = viewWithInput("Ana", "Perez");

        assertNull(view.promptNewContact());
    }

    @Test
    void eofDuringEditCancelsInsteadOfSaving() {
        assertNull(viewWithInput().promptContactChanges(ana()));
        assertNull(viewWithInput("Ana Maria").promptContactChanges(ana()));
    }

    @Test
    void cancelCommandDuringEditReturnsNull() {
        ConsoleContactView view = viewWithInput("", "!cancel");

        assertNull(view.promptContactChanges(ana()));
    }

    @Test
    void constructorRejectsNullStreams() {
        assertThrows(NullPointerException.class, () -> new ConsoleContactView(null, System.out));
        assertThrows(NullPointerException.class, () -> new ConsoleContactView(new Scanner(""), null));
    }

    @Test
    void newContactRetryPreFillsPreviousValues() {
        ContactDto draft = new ContactDto(null, "Ana", "Perez", "bad-email", "555-0001", null,
                true, "Engineer", "Acme", ContactType.WORK, ContactCategory.CUSTOMER);
        ConsoleContactView view = viewWithInput(
                "", "", "ana@example.com", "", "", "", "", "", "", "");

        ContactDto fixed = view.promptNewContact(draft);

        assertNull(fixed.id());
        assertEquals("Ana", fixed.firstName());
        assertEquals("ana@example.com", fixed.email());
        assertEquals("Acme", fixed.companyName());
    }
}
