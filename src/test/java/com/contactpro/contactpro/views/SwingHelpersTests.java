package com.contactpro.contactpro.views;

import com.contactpro.contactpro.models.ContactCategory;
import com.contactpro.contactpro.models.ContactDto;
import com.contactpro.contactpro.models.ContactType;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests the Swing building blocks that need no window on screen.
 * (The window itself, SwingContactView, is checked by running the app.)
 */
class SwingHelpersTests {

    private static ContactDto ana() {
        return new ContactDto(7, "Ana", "Perez", "ana@example.com", "555-0001",
                "Calle 1", "Santo Domingo", "DN", "DO", "10101", "Met at a conference",
                false, "Engineer", "Acme", ContactType.WORK, ContactCategory.SUPPLIER);
    }

    @Test
    void formShowsAndReadsBackEveryField() {
        ContactFormPanel form = new ContactFormPanel(ana());

        assertEquals(ana(), form.toDto(7));
    }

    @Test
    void emptyFormGivesNullsAndActiveByDefault() {
        ContactDto dto = new ContactFormPanel(null).toDto(null);

        assertNull(dto.id());
        assertNull(dto.firstName());
        assertNull(dto.email());
        assertNull(dto.contactType());
        assertTrue(dto.active());
    }

    @Test
    void tableModelShowsOneRowPerContact() {
        ContactTableModel model = new ContactTableModel();
        model.setContacts(List.of(ana()));

        assertEquals(1, model.getRowCount());
        assertEquals(7, model.getValueAt(0, 0));
        assertEquals("Ana Perez", model.getValueAt(0, 1));
        assertEquals("WORK", model.getValueAt(0, 5));
        assertEquals(false, model.getValueAt(0, 7));
        assertEquals(ana(), model.getContactAt(0));
    }
}
