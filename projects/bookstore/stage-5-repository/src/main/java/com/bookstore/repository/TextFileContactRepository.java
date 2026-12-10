package com.bookstore.repository;

import com.bookstore.model.Contact;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Keeps the contacts in a text file, one per line: firstName;lastName;phone
 * (the contacts.txt format of section 12). The file is read once and rewritten after each change.
 */
public class TextFileContactRepository implements ContactRepository {

    private static final String SEPARATOR = ";";

    private final Path file;
    private final List<Contact> contacts = new ArrayList<>();

    public TextFileContactRepository(Path file) {
        this.file = file;
        load();
    }

    @Override
    public List<Contact> findAll() {
        return List.copyOf(contacts);
    }

    @Override
    public void add(Contact contact) {
        contacts.add(contact);
        save();
    }

    @Override
    public boolean remove(Contact contact) {
        boolean removed = contacts.remove(contact);
        if (removed) {
            save();
        }
        return removed;
    }

    private void load() {
        if (!Files.exists(file)) {
            return; // first run: start with an empty list
        }
        try {
            for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
                String[] fields = line.split(SEPARATOR);
                if (fields.length == 3) {
                    contacts.add(new Contact(fields[0], fields[1], fields[2]));
                }
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot read " + file, e);
        }
    }

    private void save() {
        List<String> lines = new ArrayList<>();
        for (Contact c : contacts) {
            lines.add(String.join(SEPARATOR, c.getFirstName(), c.getLastName(), c.getPhone()));
        }
        try {
            Files.write(file, lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot write " + file, e);
        }
    }
}
