package com.contactpro.contactpro.services;

import com.contactpro.contactpro.models.ContactCategory;
import com.contactpro.contactpro.models.ContactDto;
import com.contactpro.contactpro.models.ContactType;
import com.contactpro.contactpro.repositories.InMemoryContactRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ContactServiceTests {

    private ContactService service;

    @BeforeEach
    void setUp() {
        service = new ContactService(new InMemoryContactRepository());
    }

    private static ContactDto dto(Integer id, String firstName, String lastName, String email) {
        return new ContactDto(id, firstName, lastName, email, "555-0001",
                "Calle 1", "Santo Domingo", "DN", "DO", "10101", "notes",
                true, "Engineer", "Acme", ContactType.WORK, ContactCategory.CUSTOMER);
    }

    @Test
    void createAssignsIdAndKeepsAllFields() {
        ContactDto input = dto(null, "Ana", "Perez", "ana@example.com");

        ContactDto created = service.create(input);

        assertEquals(1, created.id());
        assertEquals(new ContactDto(1, input.firstName(), input.lastName(), input.email(),
                input.phoneNumber(), input.address(), input.city(), input.state(), input.country(),
                input.zipCode(), input.notes(), input.active(), input.jobTitle(), input.companyName(),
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
}
