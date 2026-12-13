package com.contactpro.contactpro.services;

/** Thrown when an operation refers to a contact id that does not exist. */
public class ContactNotFoundException extends RuntimeException {

    private final int contactId;

    public ContactNotFoundException(int contactId) {
        super("Contact not found: " + contactId);
        this.contactId = contactId;
    }

    public int getContactId() {
        return contactId;
    }
}
