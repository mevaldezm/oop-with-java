package com.bookstore.repository;

import com.bookstore.model.Contact;
import java.util.List;

/**
 * Where the contacts are kept (book: section 20, interfaces).
 * AddressBook only knows this interface, so the storage can change
 * (memory, text file, and later a database) without changing AddressBook.
 */
public interface ContactRepository {

    List<Contact> findAll();

    void add(Contact contact);

    boolean remove(Contact contact);
}
