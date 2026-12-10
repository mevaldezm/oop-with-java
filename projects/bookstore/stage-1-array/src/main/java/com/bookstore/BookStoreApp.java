package com.bookstore;

import com.bookstore.model.Contact;
import com.bookstore.service.AddressBook;
import com.bookstore.ui.ConsoleUI;

/**
 * BookStore: the customer and contact application of the bookstore "El Come Libro".
 *
 * Stage 1: the contacts live in an array of fixed size (book: chapter 2).
 *
 *   mvn -q compile exec:java
 */
public class BookStoreApp {

    /** Small on purpose: the reader soon sees what happens when an array is full. */
    private static final int CAPACITY = 5;

    public static void main(String[] args) {
        AddressBook addressBook = new AddressBook(CAPACITY);
        addressBook.addContact(new Contact("Rubén", "Blades", "5555555551"));
        addressBook.addContact(new Contact("Pablo", "Trujillo", "5555555557"));
        addressBook.addContact(new Contact("Andrés", "García", "5555555554"));

        new ConsoleUI(addressBook).run();
    }
}
