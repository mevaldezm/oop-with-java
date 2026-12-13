package com.contactpro.contactpro.repositories;

import com.contactpro.contactpro.models.Contact;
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
    void savingSameContactAgainReplacesIt() {
        Contact ana = repository.save(newContact("Ana"));
        ana.setCity("Santo Domingo");
        repository.save(ana);

        assertEquals(1, repository.count());
        assertEquals("Santo Domingo", repository.findById(ana.getId()).orElseThrow().getCity());
    }

    @Test
    void findAllIsOrderedById() {
        Contact first = newContact("Ana");
        Contact second = newContact("Luis");
        repository.save(second);
        repository.save(first);

        List<Contact> all = repository.findAll();

        assertEquals(List.of(first, second), all);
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
    void saveNullIsRejected() {
        assertThrows(NullPointerException.class, () -> repository.save(null));
    }
}
