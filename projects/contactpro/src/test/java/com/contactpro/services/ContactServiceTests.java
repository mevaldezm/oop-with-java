package com.contactpro.services;

import com.contactpro.models.ContactCategory;
import com.contactpro.models.ContactDto;
import com.contactpro.models.ContactType;
import com.contactpro.repositories.FileContactRepository;
import com.contactpro.repositories.InMemoryContactRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class ContactServiceTests {

    private ContactService service;

    @BeforeEach
    void setUp() {
        service = new ContactService(new InMemoryContactRepository());
    }

    private static ContactDto dto(Integer id, String firstName, String lastName, String email) {
        return new ContactDto(id, firstName, lastName, email, "555-0001", "notes",
                true, "Engineer", "Acme", ContactType.WORK, ContactCategory.CUSTOMER);
    }

    @Test
    void createAssignsIdAndKeepsAllFields() {
        ContactDto input = dto(null, "Ana", "Perez", "ana@example.com");

        ContactDto created = service.create(input);

        assertEquals(1, created.id());
        assertEquals(new ContactDto(1, input.firstName(), input.lastName(), input.email(),
                input.phoneNumber(), input.notes(), input.active(), input.jobTitle(), input.companyName(),
                input.contactType(), input.contactCategory()), created);
    }

    @Test
    void createIgnoresIdInInput() {
        ContactDto created = service.create(dto(42, "Ana", "Perez", "ana@example.com"));

        assertEquals(1, created.id());
    }

    @Test
    void findByIdAndFindAll() {
        ContactDto ana = service.create(dto(null, "Ana", "Perez", "ana@example.com"));
        ContactDto luis = service.create(dto(null, "Luis", "Gomez", "luis@example.com"));

        assertEquals(ana, service.findById(ana.id()).orElseThrow());
        assertTrue(service.findById(999).isEmpty());
        assertEquals(2, service.findAll().size());
        assertEquals(luis, service.findAll().get(1));
    }

    @Test
    void updateReplacesFieldsAndKeepsId() {
        ContactDto ana = service.create(dto(null, "Ana", "Perez", "ana@example.com"));

        ContactDto updated = service.update(ana.id(), dto(null, "Ana Maria", "Perez", "ana.maria@example.com"));

        assertEquals(ana.id(), updated.id());
        assertEquals("Ana Maria", updated.firstName());
        assertEquals("ana.maria@example.com", service.findById(ana.id()).orElseThrow().email());
    }

    @Test
    void updateUnknownIdThrows() {
        ContactDto data = dto(null, "Ana", "Perez", "ana@example.com");

        ContactNotFoundException ex = assertThrows(ContactNotFoundException.class, () -> service.update(999, data));
        assertEquals(999, ex.getContactId());
    }

    @Test
    void deleteRemovesContact() {
        ContactDto ana = service.create(dto(null, "Ana", "Perez", "ana@example.com"));

        service.delete(ana.id());

        assertTrue(service.findById(ana.id()).isEmpty());
        assertThrows(ContactNotFoundException.class, () -> service.delete(ana.id()));
    }

    @Test
    void returnedDtoIsADetachedCopy() {
        ContactDto ana = service.create(dto(null, "Ana", "Perez", "ana@example.com"));
        service.update(ana.id(), dto(null, "Changed", "Perez", "ana@example.com"));

        assertEquals("Ana", ana.firstName());
    }

    @Test
    void invalidDataIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> service.create(null));
        assertThrows(IllegalArgumentException.class, () -> service.create(dto(null, " ", "Perez", null)));
        assertThrows(IllegalArgumentException.class, () -> service.create(dto(null, "Ana", null, null)));
        assertThrows(IllegalArgumentException.class, () -> service.create(dto(null, "Ana", "Perez", "not-an-email")));
        assertTrue(service.findAll().isEmpty());
    }

    @Test
    void emailIsOptional() {
        assertNull(service.create(dto(null, "Ana", "Perez", null)).email());
    }

    @Test
    void constructorRequiresRepository() {
        assertThrows(NullPointerException.class, () -> new ContactService(null));
    }

    @Test
    void blankEmailIsNormalizedToNullAndNamesAndEmailAreTrimmed() {
        ContactDto blankEmail = service.create(dto(null, "  Ana  ", "  Perez  ", "   "));
        assertEquals("Ana", blankEmail.firstName());
        assertEquals("Perez", blankEmail.lastName());
        assertNull(blankEmail.email());

        ContactDto paddedEmail = service.create(dto(null, "Luis", "Gomez", " luis@example.com "));
        assertEquals("luis@example.com", paddedEmail.email());
    }

    @Test
    void malformedEmailsWithBadDotsAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> service.create(dto(null, "Ana", "Perez", "a@.com")));
        assertThrows(IllegalArgumentException.class, () -> service.create(dto(null, "Ana", "Perez", "a@b..c")));
        assertThrows(IllegalArgumentException.class, () -> service.create(dto(null, "Ana", "Perez", "a@b.")));
    }

    @Test
    void failedUpdateDoesNotMutateStoredContact(@TempDir Path folder) throws IOException {
        Path file = folder.resolve("contacts.tsv");
        ContactService fileService = new ContactService(new FileContactRepository(file));
        ContactDto ana = fileService.create(dto(null, "Ana", "Perez", "ana@example.com"));

        // Block further writes by replacing the file with a non-empty directory
        Files.delete(file);
        Files.createDirectory(file);
        Files.writeString(file.resolve("lock"), "block move");

        assertThrows(UncheckedIOException.class,
                () -> fileService.update(ana.id(), dto(null, "Changed", "Perez", "changed@example.com")));
        ContactDto stored = fileService.findById(ana.id()).orElseThrow();
        assertEquals("Ana", stored.firstName());
        assertEquals("ana@example.com", stored.email());
    }
}
