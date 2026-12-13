package com.contactpro.contactpro;

import com.contactpro.contactpro.controllers.ContactController;
import com.contactpro.contactpro.repositories.ContactRepository;
import com.contactpro.contactpro.repositories.InMemoryContactRepository;
import com.contactpro.contactpro.services.ContactService;
import com.contactpro.contactpro.views.ConsoleContactView;

/**
 * Builds the application and starts it.
 *
 * This is the only place that chooses concrete classes. Everything else
 * depends on interfaces, so swapping the storage (e.g. a database
 * repository) or the UI (e.g. a GUI view) only changes a line here.
 */
public class ContactProApplication {

    public static void main(String[] args) {
        ContactRepository repository = new InMemoryContactRepository();  // Model: storage
        ContactService service = new ContactService(repository);          // Model: business rules
        ConsoleContactView view = new ConsoleContactView();               // View
        ContactController controller = new ContactController(service, view); // Controller

        // Declared as ConsoleContactView (not ContactView): showBanner() is a console-only extra
        view.showBanner();
        controller.start();
    }

}
