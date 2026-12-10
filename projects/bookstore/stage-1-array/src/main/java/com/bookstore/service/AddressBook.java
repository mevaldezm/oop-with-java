package com.bookstore.service;

import com.bookstore.model.Contact;

/**
 * Stage 1: the address book of chapter 2, kept in a fixed-size array.
 *
 * Limits of this stage, on purpose (they lead to stage 2):
 * - the size is fixed when the book is created: once full, nothing more fits;
 * - every search walks the whole array;
 * - the contacts are lost when the program ends.
 */
public class AddressBook {

    private Contact[] contacts;
    private int size;
    private int count = 0;

    public AddressBook(int size) {
        this.size = size;
        this.contacts = new Contact[size];
    }

    /** Adds the contact; returns false if the book is full. */
    public boolean addContact(Contact contact) {
        if (count < size) {
            contacts[count] = contact;
            count++;
            return true;
        }
        return false;
    }

    /** Removes the contact; the last one takes its place, so no hole is left. */
    public boolean removeContact(String firstName, String lastName) {
        for (int i = 0; i < count; i++) {
            if (contacts[i].getFirstName().equals(firstName)
                    && contacts[i].getLastName().equals(lastName)) {
                contacts[i] = contacts[--count];
                contacts[count] = null;
                return true;
            }
        }
        return false;
    }

    public void displayContacts() {
        for (int i = 0; i < count; i++) {
            System.out.println(contacts[i]);
        }
    }

    public void updateContact(String firstName, String lastName, String phone) {
        for (int i = 0; i < count; i++) {
            if (contacts[i].getFirstName().equals(firstName)
                    && contacts[i].getLastName().equals(lastName)) {
                contacts[i].setPhone(phone);
                return;
            }
        }
    }

    public void displayContactsByPhone(String phone) {
        for (int i = 0; i < count; i++) {
            if (contacts[i].getPhone().equals(phone)) {
                System.out.println(contacts[i]);
            }
        }
    }

    public Contact searchContact(String firstName, String lastName) {
        for (int i = 0; i < count; i++) {
            if (contacts[i].getFirstName().equals(firstName)
                    && contacts[i].getLastName().equals(lastName)) {
                return contacts[i];
            }
        }
        return null;
    }

    public void displayContactsByFirstName(String firstName) {
        for (int i = 0; i < count; i++) {
            if (contacts[i].getFirstName().equals(firstName)) {
                System.out.println(contacts[i]);
            }
        }
    }

    public void displayContactsByLastName(String lastName) {
        for (int i = 0; i < count; i++) {
            if (contacts[i].getLastName().equals(lastName)) {
                System.out.println(contacts[i]);
            }
        }
    }

    public void displayContactsByFirstNameAndLastName(String firstName, String lastName) {
        for (int i = 0; i < count; i++) {
            if (contacts[i].getFirstName().equals(firstName)
                    && contacts[i].getLastName().equals(lastName)) {
                System.out.println(contacts[i]);
            }
        }
    }

    public int getCount() {
        return count;
    }

    public int getSize() {
        return size;
    }
} //AddressBook
