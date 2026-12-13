package com.contactpro.contactpro.models;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ContactIdTests {

    @Test
    void newContactsGetUniqueIncreasingIds() {
        Contact first = new Contact("Ana", "Perez", "ana@example.com", "555-0001");
        Contact second = new Contact("Luis", "Gomez", "luis@example.com", "555-0002");
        Contact third = new Contact("Eva", "Diaz", "eva@example.com", "555-0003");

        assertTrue(first.getId() > 0);
        assertEquals(first.getId() + 1, second.getId());
        assertEquals(second.getId() + 1, third.getId());
    }
}
