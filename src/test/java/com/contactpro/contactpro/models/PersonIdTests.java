package com.contactpro.contactpro.models;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PersonIdTests {

    @Test
    void newPersonsGetUniqueIncreasingIds() {
        Contact first = new Contact("Ana", "Perez", "ana@example.com", "555-0001");
        Customer second = new Customer("Luis", "Gomez", "luis@example.com", "555-0002");
        Contact third = new Contact("Eva", "Diaz", "eva@example.com", "555-0003");

        assertTrue(first.getId() > 0);
        assertEquals(first.getId() + 1, second.getId());
        assertEquals(second.getId() + 1, third.getId());
    }
}
