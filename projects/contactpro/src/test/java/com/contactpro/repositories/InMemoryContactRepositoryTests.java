package com.contactpro.repositories;

import com.contactpro.models.Contact;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryContactRepositoryTests {

    private ContactRepository repository;

    @BeforeEach
    void setUp() {
        repository = new InMemoryContactRepository();
    }

    private static Contact newContact(String firstName) {
        return new Contact(firstName, "Test", firstName.toLowerCase() + "@example.com", "555-0000");
    }

    @Test
    void newContactHasNoIdUntilSaved() {
        Contact ana = newContact("Ana");

        assertNull(ana.getId());
        assertTrue(ana.isNew());
    }

    @Test
    void saveAssignsSequentialIdsStartingAtOne() {
        Contact ana = repository.save(newContact("Ana"));
        Contact luis = repository.save(newContact("Luis"));

        assertEquals(1, ana.getId());
        assertEquals(2, luis.getId());
        assertFalse(ana.isNew());
    }

    @Test
    void unsavedContactsDoNotConsumeIds() {
        newContact("Discarded");
        Contact ana = repository.save(newContact("Ana"));

        assertEquals(1, ana.getId());
    }

    @Test
    void eachRepositoryHasItsOwnSequence() {
        ContactRepository other = new InMemoryContactRepository();
        repository.save(newContact("Ana"));

        assertEquals(1, other.save(newContact("Luis")).getId());
    }

    @Test
    void saveThenFindById() {
        Contact ana = repository.save(newContact("Ana"));

        assertEquals(ana, repository.findById(ana.getId()).orElseThrow());
        assertTrue(repository.existsById(ana.getId()));
        assertEquals(1, repository.count());
    }

    @Test
    void findByUnknownIdIsEmpty() {
        assertTrue(repository.findById(-1).isEmpty());
        assertTrue(repository.findById(null).isEmpty());
    }

    @Test
    void savingSameContactAgainKeepsIdAndReplacesIt() {
        Contact ana = repository.save(newContact("Ana"));
        Integer id = ana.getId();
        ana.setCity("Santo Domingo");
        repository.save(ana);

        assertEquals(id, ana.getId());
        assertEquals(1, repository.count());
        assertEquals("Santo Domingo", repository.findById(id).orElseThrow().getCity());
    }

    @Test
    void findAllIsOrderedById() {
        Contact ana = repository.save(newContact("Ana"));
        Contact luis = repository.save(newContact("Luis"));
        Contact eva = repository.save(newContact("Eva"));

        assertEquals(List.of(ana, luis, eva), repository.findAll());
    }

    @Test
    void deleteById() {
        Contact ana = repository.save(newContact("Ana"));

        assertTrue(repository.deleteById(ana.getId()));
        assertFalse(repository.deleteById(ana.getId()));
        assertFalse(repository.existsById(ana.getId()));
        assertEquals(0, repository.count());
    }

    @Test
    void idCannotBeReassigned() {
        Contact ana = repository.save(newContact("Ana"));

        assertThrows(IllegalStateException.class, () -> ana.assignId(99));
    }

    @Test
    void savingAContactThatHasAnIdKeepsNewIdsAheadOfIt() {
        Contact loaded = newContact("Ana");
        loaded.assignId(7);                       // e.g. read back from a file
        repository.save(loaded);

        Contact luis = repository.save(newContact("Luis"));

        assertEquals(8, luis.getId());
    }

    @Test
    void saveNullIsRejected() {
        assertThrows(NullPointerException.class, () -> repository.save(null));
    }
}
