package com.contactpro.controllers;

import com.contactpro.models.ContactDto;
import com.contactpro.repositories.FileContactRepository;
import com.contactpro.repositories.InMemoryContactRepository;
import com.contactpro.services.ContactService;
import com.contactpro.views.MenuOption;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ContactControllerTests {

    private ContactService service;
    private ScriptedContactView view;
    private ContactController controller;

    @BeforeEach
    void setUp() {
        service = new ContactService(new InMemoryContactRepository());
        view = new ScriptedContactView();
        controller = new ContactController(service, view);
    }

    private static ContactDto dto(String firstName, String lastName, String email) {
        return new ContactDto(null, firstName, lastName, email, "555-0001",
                null, true, null, null, null, null);
    }

    @Test
    void quitShowsGoodbye() {
        view.menuChoices.add(MenuOption.QUIT);

        controller.start();

        assertTrue(view.goodbyeShown);
    }

    @Test
    void closingTheViewEndsTheLoop() {
        controller.start(); // promptMenu() returns null

        assertTrue(view.goodbyeShown);
    }

    @Test
    void addThenListThroughTheMenu() {
        view.menuChoices.addAll(List.of(MenuOption.ADD, MenuOption.LIST, MenuOption.QUIT));
        view.newContacts.add(dto("Ana", "Perez", "ana@example.com"));

        controller.start();

        assertEquals(List.of("Contact 1 added."), view.messages);
        assertEquals(1, view.shownLists.size());
        assertEquals("Ana", view.shownLists.get(0).get(0).firstName());
    }

    @Test
    void addWithInvalidDataShowsErrorAndSavesNothing() {
        view.newContacts.add(dto("Ana", "", null));

        controller.addContact();

        assertEquals(List.of("lastName is required"), view.errors);
        assertTrue(service.findAll().isEmpty());
    }

    @Test
    void aFileThatCannotBeWrittenShowsAnErrorInsteadOfStopping(@TempDir Path folder) throws IOException {
        Path notAFolder = Files.createFile(folder.resolve("blocker"));
        ContactService fileService = new ContactService(new FileContactRepository(notAFolder.resolve("contacts.tsv")));
        ContactController withFile = new ContactController(fileService, view);
        view.newContacts.add(dto("Ana", "Perez", "ana@example.com"));

        withFile.addContact();

        assertEquals(1, view.errors.size());
        assertTrue(view.errors.get(0).startsWith("Cannot write "), view.errors.get(0));
        assertTrue(view.messages.isEmpty());
        assertTrue(fileService.findAll().isEmpty());
    }

    @Test
    void cancellingAddDoesNothing() {
        controller.addContact(); // promptNewContact() returns null

        assertTrue(view.messages.isEmpty());
        assertTrue(view.errors.isEmpty());
        assertTrue(service.findAll().isEmpty());
    }

    @Test
    void viewShowsTheChosenContact() {
        ContactDto ana = service.create(dto("Ana", "Perez", "ana@example.com"));
        view.ids.add(ana.id());

        controller.viewContact();

        assertEquals(List.of(ana), view.shownContacts);
    }

    @Test
    void viewUnknownIdShowsError() {
        view.ids.add(99);

        controller.viewContact();

        assertEquals(List.of("Contact not found: 99"), view.errors);
        assertTrue(view.shownContacts.isEmpty());
    }

    @Test
    void editPassesCurrentDataToTheViewAndSavesChanges() {
        ContactDto ana = service.create(dto("Ana", "Perez", "ana@example.com"));
        view.ids.add(ana.id());
        view.changes.add(dto("Ana Maria", "Perez", "ana@example.com"));

        controller.editContact();

        assertEquals(List.of(ana), view.editedContacts);
        assertEquals("Ana Maria", service.findById(ana.id()).orElseThrow().firstName());
        assertEquals(List.of("Contact 1 updated."), view.messages);
    }

    @Test
    void deleteOnlyWhenConfirmed() {
        ContactDto ana = service.create(dto("Ana", "Perez", "ana@example.com"));

        view.ids.add(ana.id());
        view.deleteConfirmations.add(false);
        controller.deleteContact();
        assertTrue(service.findById(ana.id()).isPresent());

        view.ids.add(ana.id());
        view.deleteConfirmations.add(true);
        controller.deleteContact();
        assertTrue(service.findById(ana.id()).isEmpty());
        assertEquals(List.of("Contact 1 deleted."), view.messages);
    }

    @Test
    void constructorRequiresCollaborators() {
        assertThrows(NullPointerException.class, () -> new ContactController(null, view));
        assertThrows(NullPointerException.class, () -> new ContactController(service, null));
    }

    @Test
    void handleRejectsNullOption() {
        assertThrows(NullPointerException.class, () -> controller.handle(null));
    }

    @Test
    void addRetriesWithPreviousDraftAfterValidationError() {
        ContactDto bad = dto("Ana", "Perez", "bad-email");
        ContactDto fixed = dto("Ana", "Perez", "ana@example.com");
        view.newContacts.addAll(List.of(bad, fixed));

        controller.addContact();

        assertEquals(List.of("email is not valid: bad-email"), view.errors);
        assertEquals(List.of(bad), view.retriedNewContacts);
        assertEquals(List.of("Contact 1 added."), view.messages);
        assertEquals("ana@example.com", service.findById(1).orElseThrow().email());
    }

    @Test
    void editRetriesWithPreviousDraftAfterValidationError() {
        ContactDto ana = service.create(dto("Ana", "Perez", "ana@example.com"));
        ContactDto bad = dto("Ana Maria", "Perez", "bad-email");
        ContactDto fixed = dto("Ana Maria", "Perez", "ana.maria@example.com");
        view.ids.add(ana.id());
        view.changes.addAll(List.of(bad, fixed));

        controller.editContact();

        assertEquals(List.of("email is not valid: bad-email"), view.errors);
        assertEquals(List.of(ana, bad), view.editedContacts);
        assertEquals(List.of("Contact 1 updated."), view.messages);
        assertEquals("ana.maria@example.com", service.findById(ana.id()).orElseThrow().email());
    }
}
