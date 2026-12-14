package com.contactpro.repositories;

import com.contactpro.models.Contact;
import com.contactpro.models.ContactCategory;
import com.contactpro.models.ContactType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FileContactRepositoryTests {

    @TempDir
    Path folder;

    private Path file() {
        return folder.resolve("contacts.tsv");
    }

    /** A fresh repository on the same file, as when the application starts again. */
    private FileContactRepository reopen() {
        return new FileContactRepository(file());
    }

    private static Contact newContact(String firstName) {
        return new Contact(firstName, "Test", firstName.toLowerCase() + "@example.com", "555-0000");
    }

    @Test
    void aMissingFileMeansNoContactsYet() {
        FileContactRepository repository = reopen();

        assertEquals(0, repository.count());
        assertFalse(Files.exists(file()), "nothing is written until something is saved");
    }

    @Test
    void contactsAreStillThereAfterReopening() {
        Contact ana = newContact("Ana");
        ana.setNotes("Met at the fair");
        ana.setActive(true);
        ana.setJobTitle("Engineer");
        ana.setCompanyName("Acme");
        ana.setContactType(ContactType.WORK);
        ana.setContactCategory(ContactCategory.CUSTOMER);
        Instant updatedAt = Instant.parse("2023-11-14T22:13:20Z");
        ana.setUpdatedAt(updatedAt);
        reopen().save(ana);

        Contact read = reopen().findById(1).orElseThrow();

        assertEquals("Ana", read.getFirstName());
        assertEquals("Test", read.getLastName());
        assertEquals("ana@example.com", read.getEmail());
        assertEquals("555-0000", read.getPhoneNumber());
        assertEquals("Met at the fair", read.getNotes());
        assertTrue(read.isActive());
        assertEquals("Engineer", read.getJobTitle());
        assertEquals("Acme", read.getCompanyName());
        assertEquals(ContactType.WORK, read.getContactType());
        assertEquals(ContactCategory.CUSTOMER, read.getContactCategory());
        assertEquals(ana.getCreatedAt(), read.getCreatedAt());
        assertEquals(updatedAt, read.getUpdatedAt());
    }

    @Test
    void emptyFieldsComeBackAsNull() {
        reopen().save(new Contact("Luis", null, null, null));

        Contact read = reopen().findById(1).orElseThrow();

        assertEquals("Luis", read.getFirstName());
        assertNull(read.getLastName());
        assertNull(read.getEmail());
        assertNull(read.getContactType());
        assertFalse(read.isActive());
    }

    @Test
    void idsContinueAfterReopening() {
        FileContactRepository first = reopen();
        first.save(newContact("Ana"));
        first.save(newContact("Luis"));

        Contact eva = reopen().save(newContact("Eva"));

        assertEquals(3, eva.getId());
    }

    @Test
    void updatesAndDeletesAreSaved() {
        FileContactRepository repository = reopen();
        Contact ana = repository.save(newContact("Ana"));
        Contact luis = repository.save(newContact("Luis"));
        ana.setCompanyName("Acme");
        repository.save(ana);
        assertTrue(repository.deleteById(luis.getId()));

        FileContactRepository again = reopen();

        assertEquals(1, again.count());
        assertEquals("Acme", again.findById(ana.getId()).orElseThrow().getCompanyName());
        assertFalse(again.existsById(luis.getId()));
    }

    @Test
    void tabsLineBreaksAndBackslashesSurvive() {
        Contact ana = newContact("Ana");
        ana.setNotes("first line\nsecond\tcolumn\r\nC:\\folder\\n is not a line break");
        ana.setCompanyName("Ñandú & Cía");
        reopen().save(ana);

        Contact read = reopen().findById(1).orElseThrow();

        assertEquals(ana.getNotes(), read.getNotes());
        assertEquals("Ñandú & Cía", read.getCompanyName());
    }

    @Test
    void eachContactIsOneLineAfterTheHeader() throws IOException {
        FileContactRepository repository = reopen();
        Contact ana = newContact("Ana");
        ana.setNotes("two\nlines");
        repository.save(ana);
        repository.save(newContact("Luis"));

        List<String> lines = Files.readAllLines(file(), StandardCharsets.UTF_8);

        assertEquals(3, lines.size());
        assertTrue(lines.get(0).startsWith("id\tfirstName\tlastName"));
        assertTrue(lines.get(1).startsWith("1\tAna\t"));
        assertTrue(lines.get(2).startsWith("2\tLuis\t"));
        assertFalse(Files.exists(folder.resolve("contacts.tsv.tmp")), "the temporary file is renamed");
    }

    @Test
    void aFileWithTheWrongHeaderIsRejectedAndLeftAlone() throws IOException {
        Files.writeString(file(), "name,phone\nAna,555\n");

        IllegalStateException e = assertThrows(IllegalStateException.class, this::reopen);

        assertTrue(e.getMessage().contains("not a ContactPro contacts file"), e.getMessage());
        assertEquals("name,phone\nAna,555\n", Files.readString(file()));
    }

    @Test
    void aDamagedLineIsReportedWithItsNumber() throws IOException {
        reopen().save(newContact("Ana"));
        Files.writeString(file(), "7\tbroken\n", StandardOpenOption.APPEND);

        IllegalStateException e = assertThrows(IllegalStateException.class, this::reopen);

        assertTrue(e.getMessage().startsWith("Line 3 of "), e.getMessage());
    }

    @Test
    void anUnknownCategoryIsReportedAsDamage() throws IOException {
        reopen().save(newContact("Ana"));
        List<String> lines = Files.readAllLines(file());
        String[] fields = lines.get(1).split("\t", -1);
        fields[10] = "FRIEND";
        Files.writeString(file(), lines.get(0) + "\n" + String.join("\t", fields) + "\n");

        IllegalStateException e = assertThrows(IllegalStateException.class, this::reopen);

        assertTrue(e.getMessage().contains("FRIEND"), e.getMessage());
    }

    @Test
    void escapeAndUnescapeAreOpposites() {
        String text = "a\tb\nc\rd\\e\\n";

        assertEquals("a\\tb\\nc\\rd\\\\e\\\\n", FileContactRepository.escape(text));
        assertEquals(text, FileContactRepository.unescape(FileContactRepository.escape(text)));
    }

    @Test
    void failedSaveUpdateAndDeleteRollBackInMemoryStateAndCleanUpTempFile() throws IOException {
        FileContactRepository repository = reopen();
        Contact ana = repository.save(newContact("Ana"));

        // Replace contacts.tsv with a non-empty directory so atomic/regular move fails
        Files.delete(file());
        Files.createDirectory(file());
        Files.writeString(file().resolve("lock"), "block move");

        assertThrows(UncheckedIOException.class, () -> repository.save(newContact("Luis")));
        assertEquals(1, repository.count());
        assertFalse(Files.exists(folder.resolve("contacts.tsv.tmp")));

        Contact updated = newContact("Ana Maria");
        updated.assignId(ana.getId());
        assertThrows(UncheckedIOException.class, () -> repository.save(updated));
        assertEquals("Ana", repository.findById(ana.getId()).orElseThrow().getFirstName());
        assertFalse(Files.exists(folder.resolve("contacts.tsv.tmp")));

        assertThrows(UncheckedIOException.class, () -> repository.deleteById(ana.getId()));
        assertTrue(repository.existsById(ana.getId()));
        assertFalse(Files.exists(folder.resolve("contacts.tsv.tmp")));
    }

    @Test
    void duplicateIdsInFileAreRejectedAsDamage() throws IOException {
        reopen().save(newContact("Ana"));
        List<String> lines = Files.readAllLines(file());
        Files.writeString(file(), lines.get(0) + "\n" + lines.get(1) + "\n" + lines.get(1) + "\n");

        IllegalStateException e = assertThrows(IllegalStateException.class, this::reopen);

        assertTrue(e.getMessage().contains("duplicate id"), e.getMessage());
    }

    @Test
    void invalidActiveValueIsRejectedAsDamage() throws IOException {
        reopen().save(newContact("Ana"));
        List<String> lines = Files.readAllLines(file());
        String[] fields = lines.get(1).split("\t", -1);
        fields[6] = "yes";
        Files.writeString(file(), lines.get(0) + "\n" + String.join("\t", fields) + "\n");

        IllegalStateException e = assertThrows(IllegalStateException.class, this::reopen);

        assertTrue(e.getMessage().contains("invalid boolean value"), e.getMessage());
    }

    @Test
    void invalidTimestampIsRejectedAsDamage() throws IOException {
        reopen().save(newContact("Ana"));
        List<String> lines = Files.readAllLines(file());
        String[] fields = lines.get(1).split("\t", -1);
        fields[11] = "not-a-timestamp";
        Files.writeString(file(), lines.get(0) + "\n" + String.join("\t", fields) + "\n");

        IllegalStateException e = assertThrows(IllegalStateException.class, this::reopen);

        assertTrue(e.getMessage().startsWith("Line 2 of "), e.getMessage());
    }
}
