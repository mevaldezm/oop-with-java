package com.bookstore.ui;

import com.bookstore.model.Contact;
import com.bookstore.service.AddressBook;
import com.bookstore.util.StringUtil;
import java.util.Scanner;

/** Text menu for the address book. It only talks to AddressBook. */
public class ConsoleUI {

    private final AddressBook addressBook;
    private final Scanner in = new Scanner(System.in);

    public ConsoleUI(AddressBook addressBook) {
        this.addressBook = addressBook;
    }

    public void run() {
        while (true) {
            System.out.println();
            System.out.println("  Agenda de Contactos (" + addressBook.getCount()
                               + " de " + addressBook.getSize() + ")");
            System.out.println("  1. Listar contactos");
            System.out.println("  2. Agregar contacto");
            System.out.println("  3. Buscar por apellido");
            System.out.println("  4. Cambiar teléfono");
            System.out.println("  5. Eliminar contacto");
            System.out.println("  0. Salir");
            switch (ask("Opción")) {
                case "1" -> list();
                case "2" -> add();
                case "3" -> search();
                case "4" -> updatePhone();
                case "5" -> remove();
                case "0", "" -> {
                    System.out.println("  ¡Hasta luego!");
                    return;
                }
                default -> System.out.println("  Opción no válida.");
            }
        }
    }

    private void list() {
        printHeader();
        addressBook.displayContacts();
    }

    private void add() {
        if (addressBook.getCount() == addressBook.getSize()) {
            System.out.println("  La agenda está llena: no caben más de "
                               + addressBook.getSize() + " contactos.");
            return;
        }
        String firstName = askName("Nombre");
        String lastName = askName("Apellido");
        String phone = askPhone();
        if (addressBook.addContact(new Contact(firstName, lastName, phone))) {
            System.out.println("  Contacto agregado.");
        }
    }

    private void search() {
        String lastName = askName("Apellido");
        printHeader();
        addressBook.displayContactsByLastName(lastName);
    }

    private void updatePhone() {
        String firstName = askName("Nombre");
        String lastName = askName("Apellido");
        if (addressBook.searchContact(firstName, lastName) == null) {
            System.out.println("  No se encontró ese contacto.");
            return;
        }
        addressBook.updateContact(firstName, lastName, askPhone());
        System.out.println("  Teléfono actualizado.");
    }

    private void remove() {
        String firstName = askName("Nombre");
        String lastName = askName("Apellido");
        if (addressBook.removeContact(firstName, lastName)) {
            System.out.println("  Contacto eliminado.");
        } else {
            System.out.println("  No se encontró ese contacto.");
        }
    }

    private void printHeader() {
        System.out.println();
        System.out.println(StringUtil.rightPad("Nombre", 26, " ") + "Teléfono");
        System.out.println("-".repeat(38));
    }

    /** Names are stored as "Ana María", so the user can type them in any case. */
    private String askName(String prompt) {
        return StringUtil.toProperCase(ask(prompt));
    }

    private String askPhone() {
        String phone = ask("Teléfono (10 dígitos)");
        while (!Contact.isValidPhone(phone)) {
            phone = ask("El teléfono debe tener 10 dígitos. Teléfono");
        }
        return phone;
    }

    private String ask(String prompt) {
        System.out.print("  " + prompt + ": ");
        return in.hasNextLine() ? in.nextLine().trim() : "";
    }
}
