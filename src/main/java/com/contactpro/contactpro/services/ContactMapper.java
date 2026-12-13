package com.contactpro.contactpro.services;

import com.contactpro.contactpro.models.Contact;
import com.contactpro.contactpro.models.ContactDto;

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
                contact.getAddress(),
                contact.getCity(),
                contact.getState(),
                contact.getCountry(),
                contact.getZipCode(),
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

    /** Copies every editable field from the DTO onto the contact. The id is never changed. */
    static void copyEditableFields(ContactDto dto, Contact contact) {
        contact.setFirstName(dto.firstName());
        contact.setLastName(dto.lastName());
        contact.setEmail(dto.email());
        contact.setPhoneNumber(dto.phoneNumber());
        contact.setAddress(dto.address());
        contact.setCity(dto.city());
        contact.setState(dto.state());
        contact.setCountry(dto.country());
        contact.setZipCode(dto.zipCode());
        contact.setNotes(dto.notes());
        contact.setActive(dto.active());
        contact.setJobTitle(dto.jobTitle());
        contact.setCompanyName(dto.companyName());
        contact.setContactType(dto.contactType());
        contact.setContactCategory(dto.contactCategory());
    }
}
