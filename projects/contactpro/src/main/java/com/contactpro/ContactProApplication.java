package com.contactpro;

import com.contactpro.controllers.ContactController;
import com.contactpro.repositories.ContactRepository;
import com.contactpro.repositories.FileContactRepository;
import com.contactpro.repositories.InMemoryContactRepository;
import com.contactpro.services.ContactService;
import com.contactpro.views.ConsoleContactView;
import com.contactpro.views.ContactView;
import com.contactpro.views.SwingContactView;

import javax.swing.JOptionPane;
import java.awt.GraphicsEnvironment;
import java.io.UncheckedIOException;
import java.nio.file.Path;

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
    private static final String USAGE = "Usage: ContactPro [--gui] [--memory] [--help]";

    record Options(boolean gui, boolean memory, boolean help) {
    }

    public static void main(String[] args) {
        Options options;
        try {
            options = parseArgs(args);
        } catch (IllegalArgumentException e) {
            System.err.println(e.getMessage());
            System.err.println(USAGE);
            System.exit(1);
            return;
        }
        if (options.help()) {
            System.out.println(USAGE);
            return;
        }

        ContactRepository repository;                                                      // Model: storage
        try {
            repository = options.memory()
                    ? new InMemoryContactRepository()
                    : new FileContactRepository(CONTACTS_FILE);
        } catch (IllegalStateException | UncheckedIOException e) {
            reportStartupError(options.gui(), e.getMessage());
            System.exit(1);
            return;
        }
        ContactService service = new ContactService(repository);                          // Model: business rules
        if (options.gui() && GraphicsEnvironment.isHeadless()) {
            reportStartupError(false, "no display available for --gui mode");
            System.exit(1);
            return;
        }
        ContactView view = options.gui() ? new SwingContactView() : createConsoleView();  // View
        ContactController controller = new ContactController(service, view);              // Controller

        controller.start();
    }

    static Options parseArgs(String[] args) {
        boolean gui = false;
        boolean memory = false;
        boolean help = false;
        if (args != null) {
            for (String arg : args) {
                switch (arg) {
                    case "--gui" -> gui = true;
                    case "--memory" -> memory = true;
                    case "--help", "-h" -> help = true;
                    default -> throw new IllegalArgumentException("Unknown option: " + arg);
                }
            }
        }
        return new Options(gui, memory, help);
    }

    private static void reportStartupError(boolean gui, String reason) {
        String message = "ContactPro cannot start: " + reason;
        System.err.println(message);
        if (gui && !GraphicsEnvironment.isHeadless()) {
            JOptionPane.showMessageDialog(null, message, "ContactPro", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** The banner is a console-only extra (not part of ContactView). */
    private static ContactView createConsoleView() {
        ConsoleContactView console = new ConsoleContactView();
        console.showBanner();
        return console;
    }

}
