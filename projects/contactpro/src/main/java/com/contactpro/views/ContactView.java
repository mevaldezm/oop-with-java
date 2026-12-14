package com.contactpro.views;

import com.contactpro.models.ContactDto;

import java.util.List;

/**
 * The "V" in MVC: everything the controller needs from a user interface.
 *
 * The controller only talks to this interface, so the same controller works
 * with a console, a desktop window or a web page. Each front end is just
 * another class that implements ContactView.
 *
 * prompt* methods ask the user for something; returning null means
 * "cancelled". show* methods only display information.
 */
public interface ContactView {

    /** @return the option picked, or null if the user closed the UI */
    MenuOption promptMenu();

    /** @return the id typed by the user, or null if cancelled */
    Integer promptContactId();

    /** @return the data for a new contact, or null if cancelled */
    ContactDto promptNewContact();

    /**
     * Asks for the data of a new contact, pre-filled with a previous attempt
     * (for example after a validation error) so the user can fix it without
     * retyping every field.
     *
     * @param initial the previously entered values, or null for an empty form
     * @return the data for a new contact, or null if cancelled
     */
    default ContactDto promptNewContact(ContactDto initial) {
        return promptNewContact();
    }

    /**
     * Lets the user edit an existing contact.
     *
     * @param current the contact as it is now, to pre-fill the form
     * @return the edited data, or null if cancelled
     */
    ContactDto promptContactChanges(ContactDto current);

    /** @return true if the user confirms deleting this contact */
    boolean confirmDelete(ContactDto contact);

    void showContacts(List<ContactDto> contacts);

    void showContact(ContactDto contact);

    void showMessage(String message);

    void showError(String message);

    void showGoodbye();
}
