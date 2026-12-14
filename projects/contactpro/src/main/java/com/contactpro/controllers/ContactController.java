package com.contactpro.controllers;

import com.contactpro.models.ContactDto;
import com.contactpro.services.ContactNotFoundException;
import com.contactpro.services.ContactService;
import com.contactpro.views.ContactView;
import com.contactpro.views.MenuOption;

import java.io.UncheckedIOException;
import java.util.Objects;
import java.util.Optional;

/**
 * The "C" in MVC: connects the view (what the user sees) to the model
 * (ContactService and the data behind it).
 *
 * The controller decides what happens next, but never draws anything and
 * never stores anything itself:
 *   - it asks the view what the user wants   (view.prompt...)
 *   - it asks the service to do the work     (service.create, update, ...)
 *   - it tells the view what to show         (view.show...)
 *
 * An UncheckedIOException means the storage could not be written (e.g. the
 * contacts file is open in another program); it is shown as an error.
 *
 * Both collaborators are passed in through the constructor ("dependency
 * injection"), so any ContactView and any ContactService can be used,
 * including fakes in tests.
 */
public class ContactController {

    private final ContactService service;
    private final ContactView view;

    public ContactController(ContactService service, ContactView view) {
        this.service = Objects.requireNonNull(service, "service must not be null");
        this.view = Objects.requireNonNull(view, "view must not be null");
    }

    /** Shows the menu and runs the chosen action until the user quits. */
    public void start() {
        while (true) {
            MenuOption option = view.promptMenu();
            if (option == null || option == MenuOption.QUIT) {
                break;
            }
            handle(option);
        }
        view.showGoodbye();
    }

    /** Runs one menu action. */
    public void handle(MenuOption option) {
        Objects.requireNonNull(option, "option must not be null");
        switch (option) {
            case LIST -> listContacts();
            case VIEW -> viewContact();
            case ADD -> addContact();
            case EDIT -> editContact();
            case DELETE -> deleteContact();
            case QUIT -> { }
        }
    }

    public void listContacts() {
        view.showContacts(service.findAll());
    }

    public void viewContact() {
        findChosenContact().ifPresent(view::showContact);
    }

    public void addContact() {
        ContactDto draft = null;
        while (true) {
            ContactDto input = draft == null ? view.promptNewContact() : view.promptNewContact(draft);
            if (input == null) {
                return;
            }
            try {
                ContactDto created = service.create(input);
                view.showMessage("Contact " + created.id() + " added.");
                return;
            } catch (IllegalArgumentException e) {
                view.showError(e.getMessage());
                draft = input;
            } catch (UncheckedIOException e) {
                view.showError(e.getMessage());
                return;
            }
        }
    }

    public void editContact() {
        Optional<ContactDto> current = findChosenContact();
        if (current.isEmpty()) {
            return;
        }
        ContactDto draft = current.get();
        while (true) {
            ContactDto changes = view.promptContactChanges(draft);
            if (changes == null) {
                return;
            }
            try {
                ContactDto updated = service.update(current.get().id(), changes);
                view.showMessage("Contact " + updated.id() + " updated.");
                return;
            } catch (IllegalArgumentException e) {
                view.showError(e.getMessage());
                draft = changes;
            } catch (ContactNotFoundException | UncheckedIOException e) {
                view.showError(e.getMessage());
                return;
            }
        }
    }

    public void deleteContact() {
        Optional<ContactDto> contact = findChosenContact();
        if (contact.isEmpty() || !view.confirmDelete(contact.get())) {
            return;
        }
        try {
            service.delete(contact.get().id());
            view.showMessage("Contact " + contact.get().id() + " deleted.");
        } catch (ContactNotFoundException | UncheckedIOException e) {
            view.showError(e.getMessage());
        }
    }

    /**
     * Asks the view for an id and looks the contact up.
     * Shows an error and returns empty if no contact has that id.
     */
    private Optional<ContactDto> findChosenContact() {
        Integer id = view.promptContactId();
        if (id == null) {
            return Optional.empty();
        }
        Optional<ContactDto> contact = service.findById(id);
        if (contact.isEmpty()) {
            view.showError("Contact not found: " + id);
        }
        return contact;
    }
}
