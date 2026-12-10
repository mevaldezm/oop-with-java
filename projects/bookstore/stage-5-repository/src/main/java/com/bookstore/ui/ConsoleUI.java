package com.bookstore.ui;

import com.bookstore.model.Contact;
import com.bookstore.service.AddressBook;
import com.bookstore.util.StringUtil;
import java.util.List;
import java.util.Scanner;

/** Text menu for the address book. It only talks to AddressBook, never to the storage. */
public class ConsoleUI {

    private final AddressBook addressBook;
    private final Scanner in = new Scanner(System.in);

    public ConsoleUI(AddressBook addressBook) {
        this.addressBook = addressBook;
    }

    public void run() {
        while (true) {
            System.out.println();
            System.out.println("  Agenda de Contactos (" + addressBook.count() + ")");
            System.out.println("  1. Listar contactos");
            System.out.println("  2. Agregar contacto");
            System.out.println("  3. Buscar contacto");
            System.out.println("  4. Eliminar contacto");
            System.out.println("  0. Salir");
            switch (ask("Opción")) {
                case "1" -> print(addressBook.listContacts());
                case "2" -> add();
                case "3" -> print(addressBook.search(ask("Nombre o apellido")));
                case "4" -> remove();
                case "0", "" -> {
                    System.out.println("  ¡Hasta luego!");
                    return;
                }
                default -> System.out.println("  Opción no válida.");
            }
        }
    }

    private void add() {
        String firstName = StringUtil.toProperCase(ask("Nombre"));
        String lastName = StringUtil.toProperCase(ask("Apellido"));
        String phone = ask("Teléfono (10 dígitos)");
        while (!Contact.isValidPhone(phone)) {
            phone = ask("El teléfono debe tener 10 dígitos. Teléfono");
        }
        addressBook.addContact(new Contact(firstName, lastName, phone));
        System.out.println("  Contacto agregado.");
    }

    private void remove() {
        List<Contact> found = addressBook.search(ask("Nombre o apellido del contacto a eliminar"));
        if (found.isEmpty()) {
            System.out.println("  No se encontró ningún contacto.");
            return;
        }
        for (int i = 0; i < found.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + found.get(i));
        }
        String choice = ask("Número a eliminar (Enter para cancelar)");
        try {
            int n = Integer.parseInt(choice);
            if (n >= 1 && n <= found.size() && addressBook.removeContact(found.get(n - 1))) {
                System.out.println("  Contacto eliminado.");
                return;
            }
        } catch (NumberFormatException ignored) {
            // not a number: cancel
        }
        System.out.println("  No se eliminó nada.");
    }

    private void print(List<Contact> contacts) {
        System.out.println();
        System.out.println("  " + StringUtil.rightPad("Nombre", 26, " ") + "Teléfono");
        System.out.println("  " + "-".repeat(38));
        for (Contact c : contacts) {
            System.out.println("  " + c);
        }
        if (contacts.isEmpty()) {
            System.out.println("  (ninguno)");
        }
    }

    private String ask(String prompt) {
        System.out.print("  " + prompt + ": ");
        return in.hasNextLine() ? in.nextLine().trim() : "";
    }
}
