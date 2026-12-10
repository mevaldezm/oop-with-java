// Book, section 11: Class Members (Static).
// Run from this folder: java ContactApp.java
import java.util.ArrayList;
import java.util.List;

class ContactApp {

    public static void main(String[] args) {
        ContactManager contactManager = new ContactManager();
        contactManager.addContact(new Contact("John", "Smith", "5555555551"));
        contactManager.addContact(new Contact("Juan", "Perez", "5555555552"));
        contactManager.printContacts();
    }
}

class Contact {

    private String firstName;
    private String lastName;
    private String phoneNumber;

    public Contact(String firstName, String lastName, String phoneNumber) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.phoneNumber = phoneNumber;
    }

    @Override
    public String toString() {
        String fullName = String.format("%s, %s", lastName, firstName);
        return StringUtil.rightPad(fullName, 25, ".") + " " + StringUtil.formatPhoneNumber(phoneNumber);
    }
}

class ContactManager {

    private final List<Contact> contacts = new ArrayList<>();

    public void addContact(Contact contact) {
        contacts.add(contact);
    }

    public void printContacts() {
        System.out.println("        Listado de contactos");
        System.out.println();
        System.out.println(StringUtil.rightPad("Nombre", 26, " ") + "Telefono");
        System.out.println("-".repeat(46));
        for (Contact contact : contacts) {
            System.out.println(contact);
        }
    }
}

class StringUtil {

    public static String formatPhoneNumber(String phone) {
        if (phone == null || phone.length() != 10) {
            return phone == null ? "" : phone;
        }
        return phone.substring(0, 3) + "-" + phone.substring(3, 6) + "-" + phone.substring(6);
    }

    public static String rightPad(String str, int length, String padChar) {
        if (str == null || str.length() >= length) {
            return str;
        }
        return str + padChar.substring(0, 1).repeat(length - str.length());
    }
}
