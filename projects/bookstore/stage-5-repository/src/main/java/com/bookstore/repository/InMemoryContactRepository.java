package com.bookstore.repository;

import com.bookstore.model.Contact;
import java.util.ArrayList;
import java.util.List;

/** Keeps the contacts in a list; they are lost when the program ends. */
public class InMemoryContactRepository implements ContactRepository {

    private final List<Contact> contacts = new ArrayList<>();

    @Override
    public List<Contact> findAll() {
        return List.copyOf(contacts);
    }

    @Override
    public void add(Contact contact) {
        contacts.add(contact);
    }

    @Override
    public boolean remove(Contact contact) {
        return contacts.remove(contact);
    }
}
