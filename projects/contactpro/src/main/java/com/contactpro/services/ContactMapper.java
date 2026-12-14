package com.contactpro.services;

import com.contactpro.models.Contact;
import com.contactpro.models.ContactDto;

/** Converts between {@link Contact} entities and {@link ContactDto}s. */
final class ContactMapper {

    private ContactMapper() {
    }

    static ContactDto toDto(Contact contact) {
        return new ContactDto(
                contact.getId(),
                contact.getFirstName(),
                contact.getLastName(),
                contact.getEmail(),
                contact.getPhoneNumber(),
                contact.getNotes(),
                contact.isActive(),
                contact.getJobTitle(),
                contact.getCompanyName(),
                contact.getContactType(),
                contact.getContactCategory());
    }

    /** Creates a new, unsaved contact from the DTO. The DTO's id is ignored. */
    static Contact toNewEntity(ContactDto dto) {
        Contact contact = new Contact(dto.firstName(), dto.lastName(), dto.email(), dto.phoneNumber());
        copyEditableFields(dto, contact);
        return contact;
    }

    /**
     * Creates an updated copy of an existing contact without mutating the original
     * stored entity, preserving its id and audit metadata.
     */
    static Contact toUpdatedEntity(Contact existing, ContactDto dto) {
        Contact updated = new Contact(dto.firstName(), dto.lastName(), dto.email(), dto.phoneNumber());
        if (existing.getId() != null) {
            updated.assignId(existing.getId());
        }
        updated.setCreatedAt(existing.getCreatedAt());
        copyEditableFields(dto, updated);
        return updated;
    }

    /** Copies every editable field from the DTO onto the contact. The id is never changed. */
    static void copyEditableFields(ContactDto dto, Contact contact) {
        contact.setFirstName(dto.firstName());
        contact.setLastName(dto.lastName());
        contact.setEmail(dto.email());
        contact.setPhoneNumber(dto.phoneNumber());
        contact.setNotes(dto.notes());
        contact.setActive(dto.active());
        contact.setJobTitle(dto.jobTitle());
        contact.setCompanyName(dto.companyName());
        contact.setContactType(dto.contactType());
        contact.setContactCategory(dto.contactCategory());
    }
}
