package com.bookstore.service;

import com.bookstore.model.Contact;
import com.bookstore.repository.ContactRepository;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * The address book's operations (book: chapter 2). It receives its repository
 * (composition), so it works the same with any storage.
 */
public class AddressBook {

    private static final Comparator<Contact> BY_NAME =
        Comparator.comparing(Contact::getLastName, String.CASE_INSENSITIVE_ORDER)
                  .thenComparing(Contact::getFirstName, String.CASE_INSENSITIVE_ORDER);

    private final ContactRepository repository;

    public AddressBook(ContactRepository repository) {
        this.repository = repository;
    }

    public void addContact(Contact contact) {
        repository.add(contact);
    }

    /** All contacts, sorted by last name and first name. */
    public List<Contact> listContacts() {
        List<Contact> all = new ArrayList<>(repository.findAll());
        all.sort(BY_NAME);
        return all;
    }

    /** Contacts whose name contains the text, ignoring upper and lower case. */
    public List<Contact> search(String text) {
        String wanted = text.toLowerCase();
        List<Contact> found = new ArrayList<>();
        for (Contact c : listContacts()) {
            if (c.getFullName().toLowerCase().contains(wanted)) {
                found.add(c);
            }
        }
        return found;
    }

    public boolean removeContact(Contact contact) {
        return repository.remove(contact);
    }

    public int count() {
        return repository.findAll().size();
    }
}
