package com.contactpro;

import com.contactpro.controllers.ContactController;
import com.contactpro.repositories.ContactRepository;
import com.contactpro.repositories.FileContactRepository;
import com.contactpro.repositories.InMemoryContactRepository;
import com.contactpro.services.ContactService;
import com.contactpro.views.ConsoleContactView;
import com.contactpro.views.ContactView;
import com.contactpro.views.SwingContactView;

import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;

/**
 * Builds the application and starts it.
 *
 * This is the only place that chooses concrete classes. Everything else
 * depends on interfaces, so swapping the storage (e.g. a database
 * repository) or the UI only changes a line here.
 *
 * Usage: no arguments for the terminal, "--gui" for a desktop window.
 * Contacts are saved in contacts.tsv in the current folder; "--memory"
 * keeps them in memory only (nothing is saved).
 */
public class ContactProApplication {

    static final Path CONTACTS_FILE = Path.of("contacts.tsv");

    public static void main(String[] args) {
        List<String> options = Arrays.asList(args);
        boolean gui = options.contains("--gui");
        boolean memory = options.contains("--memory");

        ContactRepository repository;                                              // Model: storage
        try {
            repository = memory ? new InMemoryContactRepository() : new FileContactRepository(CONTACTS_FILE);
        } catch (IllegalStateException | UncheckedIOException e) {
            System.err.println("ContactPro cannot start: " + e.getMessage());
            System.exit(1);
            return;
        }
        ContactService service = new ContactService(repository);                  // Model: business rules
        ContactView view = gui ? new SwingContactView() : createConsoleView();   // View
        ContactController controller = new ContactController(service, view);     // Controller

        controller.start();
    }

    /** The banner is a console-only extra (not part of ContactView). */
    private static ContactView createConsoleView() {
        ConsoleContactView console = new ConsoleContactView();
        console.showBanner();
        return console;
    }

}
