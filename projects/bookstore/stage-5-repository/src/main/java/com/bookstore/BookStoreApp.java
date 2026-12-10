package com.bookstore;

import com.bookstore.repository.ContactRepository;
import com.bookstore.repository.InMemoryContactRepository;
import com.bookstore.repository.TextFileContactRepository;
import com.bookstore.service.AddressBook;
import com.bookstore.ui.ConsoleUI;
import java.nio.file.Path;

/**
 * BookStore: the customer and contact application of the bookstore "El Come Libro".
 *
 *   mvn -q compile exec:java                               contacts.txt (default)
 *   mvn -q compile exec:java -Dexec.args="--memory"        in memory only
 *
 * The storage is chosen here, in one place; the rest of the program does not know which it is.
 */
public class BookStoreApp {

    public static void main(String[] args) {
        ContactRepository repository = (args.length > 0 && args[0].equals("--memory"))
            ? new InMemoryContactRepository()
            : new TextFileContactRepository(Path.of("contacts.txt"));

        new ConsoleUI(new AddressBook(repository)).run();
    }
}
