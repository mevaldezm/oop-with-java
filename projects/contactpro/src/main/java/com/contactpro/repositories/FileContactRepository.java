package com.contactpro.repositories;

import com.contactpro.models.Contact;
import com.contactpro.models.ContactCategory;
import com.contactpro.models.ContactType;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * A {@link ContactRepository} that keeps contacts in a text file, so they are
 * still there the next time the application starts.
 *
 * It reuses {@link InMemoryContactRepository} for everything except storage
 * (composition): the contacts are read from the file once, when the
 * repository is created, and the whole file is written again after every
 * change. That is simple and plenty fast for a personal contact list.
 *
 * The file is plain UTF-8 text: a header line with the column names, then one
 * contact per line, with the fields separated by tabs. A tab, a line break or
 * a backslash inside a field is written as {@code \t}, {@code \n}, {@code \r}
 * or {@code \\}, so every contact stays on one line. An empty field means
 * "no value".
 */
public class FileContactRepository implements ContactRepository {

    private static final String[] COLUMNS = {
            "id", "firstName", "lastName", "email", "phoneNumber", "notes", "active",
            "jobTitle", "companyName", "contactType", "contactCategory", "createdAt", "updatedAt"};
    private static final String HEADER = String.join("\t", COLUMNS);

    private final Path file;
    private final InMemoryContactRepository contacts = new InMemoryContactRepository();

    /**
     * Opens the repository and loads the contacts in {@code file}. A missing
     * file is fine: it is created by the first save.
     *
     * @throws UncheckedIOException  if the file cannot be read
     * @throws IllegalStateException if the file is not a ContactPro contacts
     *                               file or a line is damaged; the file is left
     *                               untouched so no contact is lost
     */
    public FileContactRepository(Path file) {
        this.file = Objects.requireNonNull(file, "file must not be null");
        load();
    }

    @Override
    public synchronized Contact save(Contact contact) {
        Objects.requireNonNull(contact, "contact must not be null");
        boolean isNew = contact.isNew();
        Contact previous = isNew ? null : contacts.findById(contact.getId()).orElse(null);
        Contact saved = contacts.save(contact);
        try {
            write();
            return saved;
        } catch (RuntimeException e) {
            if (isNew || previous == null) {
                contacts.deleteById(saved.getId());
            } else {
                contacts.save(previous);
            }
            throw e;
        }
    }

    @Override
    public Optional<Contact> findById(Integer id) {
        return contacts.findById(id);
    }

    /** @return all contacts ordered by id */
    @Override
    public List<Contact> findAll() {
        return contacts.findAll();
    }

    @Override
    public boolean existsById(Integer id) {
        return contacts.existsById(id);
    }

    @Override
    public synchronized boolean deleteById(Integer id) {
        Optional<Contact> previous = contacts.findById(id);
        if (previous.isEmpty()) {
            return false;
        }
        contacts.deleteById(id);
        try {
            write();
            return true;
        } catch (RuntimeException e) {
            contacts.save(previous.get());
            throw e;
        }
    }

    @Override
    public long count() {
        return contacts.count();
    }

    // ---------------------------------------------------------------- reading

    private void load() {
        if (Files.notExists(file)) {
            return;
        }
        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String header = reader.readLine();
            if (header == null) {
                return;                                   // an empty file: no contacts yet
            }
            if (!header.equals(HEADER)) {
                throw new IllegalStateException(file + " is not a ContactPro contacts file "
                        + "(its first line should list the columns: " + String.join(", ", COLUMNS) + ")");
            }
            String line;
            int lineNumber = 1;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (!line.isBlank()) {
                    Contact contact = toContact(line, lineNumber);
                    if (contacts.existsById(contact.getId())) {
                        throw damaged(lineNumber, "duplicate id: " + contact.getId());
                    }
                    contacts.save(contact);
                }
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot read " + file, e);
        }
    }

    private Contact toContact(String line, int lineNumber) {
        String[] fields = line.split("\t", -1);
        if (fields.length != COLUMNS.length) {
            throw damaged(lineNumber, "it has " + fields.length + " fields instead of " + COLUMNS.length);
        }
        for (int i = 0; i < fields.length; i++) {
            fields[i] = unescape(fields[i]);
        }
        try {
            Contact contact = new Contact(text(fields[1]), text(fields[2]), text(fields[3]), text(fields[4]));
            contact.assignId(Integer.parseInt(fields[0]));
            contact.setNotes(text(fields[5]));
            contact.setActive(parseBoolean(fields[6]));
            contact.setJobTitle(text(fields[7]));
            contact.setCompanyName(text(fields[8]));
            contact.setContactType(fields[9].isEmpty() ? null : ContactType.valueOf(fields[9]));
            contact.setContactCategory(fields[10].isEmpty() ? null : ContactCategory.valueOf(fields[10]));
            contact.setCreatedAt(instant(fields[11]));
            contact.setUpdatedAt(instant(fields[12]));
            return contact;
        } catch (IllegalArgumentException | DateTimeParseException e) { // bad number, timestamp, or enum
            throw damaged(lineNumber, e.getMessage());
        }
    }

    private IllegalStateException damaged(int lineNumber, String reason) {
        return new IllegalStateException("Line " + lineNumber + " of " + file + " is damaged: " + reason);
    }

    private static String text(String field) {
        return field.isEmpty() ? null : field;
    }

    private static Instant instant(String field) {
        return field.isEmpty() ? null : Instant.parse(field);
    }

    private static boolean parseBoolean(String field) {
        if ("true".equals(field)) {
            return true;
        }
        if ("false".equals(field)) {
            return false;
        }
        throw new IllegalArgumentException("invalid boolean value: " + field);
    }

    // ---------------------------------------------------------------- writing

    /**
     * Writes every contact to a temporary file next to the real one, then
     * replaces the real file with it. If the program stops halfway, the old
     * file is still complete.
     */
    private void write() {
        Path temporary = file.resolveSibling(file.getFileName() + ".tmp");
        boolean moved = false;
        try {
            Path folder = file.toAbsolutePath().getParent();
            if (folder != null) {
                Files.createDirectories(folder);
            }
            try (BufferedWriter writer = Files.newBufferedWriter(temporary, StandardCharsets.UTF_8)) {
                writer.write(HEADER);
                writer.newLine();
                for (Contact contact : contacts.findAll()) {
                    writer.write(toLine(contact));
                    writer.newLine();
                }
            }
            try {
                Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING);
            }
            moved = true;
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot write " + file, e);
        } finally {
            if (!moved) {
                try {
                    Files.deleteIfExists(temporary);
                } catch (IOException ignored) {
                    // Best-effort cleanup of the temporary file
                }
            }
        }
    }

    private static String toLine(Contact c) {
        Object[] values = {
                c.getId(), c.getFirstName(), c.getLastName(), c.getEmail(), c.getPhoneNumber(),
                c.getNotes(), c.isActive(), c.getJobTitle(), c.getCompanyName(),
                c.getContactType(), c.getContactCategory(), c.getCreatedAt(), c.getUpdatedAt()};
        StringBuilder line = new StringBuilder();
        for (int i = 0; i < values.length; i++) {
            if (i > 0) {
                line.append('\t');
            }
            line.append(values[i] == null ? "" : escape(values[i].toString()));
        }
        return line.toString();
    }

    // --------------------------------------------------------------- escaping

    static String escape(String text) {
        StringBuilder out = new StringBuilder(text.length());
        for (char ch : text.toCharArray()) {
            switch (ch) {
                case '\\' -> out.append("\\\\");
                case '\t' -> out.append("\\t");
                case '\n' -> out.append("\\n");
                case '\r' -> out.append("\\r");
                default -> out.append(ch);
            }
        }
        return out.toString();
    }

    static String unescape(String text) {
        StringBuilder out = new StringBuilder(text.length());
        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);
            if (ch == '\\' && i + 1 < text.length()) {
                char next = text.charAt(++i);
                switch (next) {
                    case 't' -> out.append('\t');
                    case 'n' -> out.append('\n');
                    case 'r' -> out.append('\r');
                    default -> out.append(next);           // "\\" and anything unexpected
                }
            } else {
                out.append(ch);
            }
        }
        return out.toString();
    }
}
