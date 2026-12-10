package com.bookstore.model;

import com.bookstore.util.StringUtil;

/**
 * A person the business keeps in touch with (book: sections 3-10).
 * The fields are private: the phone can only change through setPhone, which cleans and
 * validates it (encapsulation, section 8).
 */
public class Contact {

    private String firstName;
    private String lastName;
    private String phone;

    public Contact() {
        this("", "", "");
    }

    public Contact(String firstName, String lastName, String phone) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.phone = (phone == null || phone.isEmpty()) ? "" : checkedPhone(phone);
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getPhone() {
        return phone;
    }

    /** Keeps only the digits; rejects a phone that does not have 10 of them. */
    public void setPhone(String phone) {
        this.phone = checkedPhone(phone);
    }

    public String getFullName() {
        return lastName + ", " + firstName;
    }

    /** True if the phone has 10 digits once spaces, dashes and parentheses are removed. */
    public static boolean isValidPhone(String phone) {
        return validatePhone(cleanPhone(phone));
    }

    private static String checkedPhone(String phone) {
        String digits = cleanPhone(phone);
        if (!validatePhone(digits)) {
            throw new IllegalArgumentException("Invalid phone: " + phone);
        }
        return digits;
    }

    private static String cleanPhone(String phone) {
        return phone == null ? null : phone.replaceAll("\\D", "");
    }

    private static boolean validatePhone(String phone) {
        return phone != null && phone.length() == 10;
    }

    @Override
    public String toString() {
        return StringUtil.rightPad(getFullName(), 25, ".") + " "
             + StringUtil.formatPhoneNumber(phone);
    }
}
