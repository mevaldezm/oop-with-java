package com.contactpro.contactpro;

import com.contactpro.contactpro.controllers.ContactController;
import com.contactpro.contactpro.repositories.ContactRepository;
import com.contactpro.contactpro.repositories.InMemoryContactRepository;
import com.contactpro.contactpro.services.ContactService;
import com.contactpro.contactpro.views.ConsoleContactView;
import com.contactpro.contactpro.views.ContactView;
import com.contactpro.contactpro.views.SwingContactView;

import java.util.Arrays;

/**
 * Builds the application and starts it.
 *
 * This is the only place that chooses concrete classes. Everything else
 * depends on interfaces, so swapping the storage (e.g. a database
 * repository) or the UI only changes a line here.
 *
 * Usage: no arguments for the terminal, "--gui" for a desktop window.
 */
public class ContactProApplication {

    public static void main(String[] args) {
        boolean gui = Arrays.asList(args).contains("--gui");

        ContactRepository repository = new InMemoryContactRepository();          // Model: storage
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
