package com.contactpro.contactpro.views;

import com.contactpro.contactpro.models.ContactCategory;
import com.contactpro.contactpro.models.ContactDto;
import com.contactpro.contactpro.models.ContactType;

import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

/**
 * A form with one input per contact field, used by SwingContactView to add,
 * edit and view contacts.
 *
 * It only converts between what is typed and a ContactDto. It does not check
 * the data: the rules live in ContactService, whatever the UI is.
 */
class ContactFormPanel extends JPanel {

    private final JTextField firstName = new JTextField(20);
    private final JTextField lastName = new JTextField(20);
    private final JTextField email = new JTextField(20);
    private final JTextField phone = new JTextField(20);
    private final JTextField address = new JTextField(20);
    private final JTextField city = new JTextField(20);
    private final JTextField state = new JTextField(20);
    private final JTextField country = new JTextField(20);
    private final JTextField zipCode = new JTextField(20);
    private final JTextField jobTitle = new JTextField(20);
    private final JTextField company = new JTextField(20);
    private final JComboBox<ContactType> type = enumChoice(ContactType.values());
    private final JComboBox<ContactCategory> category = enumChoice(ContactCategory.values());
    private final JCheckBox active = new JCheckBox("Active", true);
    private final JTextArea notes = new JTextArea(3, 20);

    private int row = 0;

    /** @param contact the values to show, or null for an empty "new contact" form */
    ContactFormPanel(ContactDto contact) {
        super(new GridBagLayout());
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        notes.setLineWrap(true);
        notes.setWrapStyleWord(true);

        addRow("First name *", firstName);
        addRow("Last name *", lastName);
        addRow("Email", email);
        addRow("Phone", phone);
        addRow("Address", address);
        addRow("City", city);
        addRow("State", state);
        addRow("Country", country);
        addRow("Zip code", zipCode);
        addRow("Job title", jobTitle);
        addRow("Company", company);
        addRow("Type", type);
        addRow("Category", category);
        addRow("", active);
        addRow("Notes", new JScrollPane(notes));

        if (contact != null) {
            fill(contact);
        }
    }

    /** Reads the form. Empty text fields become null. */
    ContactDto toDto(Integer id) {
        return new ContactDto(
                id,
                text(firstName), text(lastName), text(email), text(phone),
                text(address), text(city), text(state), text(country), text(zipCode),
                text(notes.getText()),
                active.isSelected(),
                text(jobTitle), text(company),
                (ContactType) type.getSelectedItem(),
                (ContactCategory) category.getSelectedItem());
    }

    /** Turns the form into a read-only display. */
    void setReadOnly() {
        for (JTextField field : new JTextField[] {
                firstName, lastName, email, phone, address, city, state,
                country, zipCode, jobTitle, company }) {
            field.setEditable(false);
        }
        notes.setEditable(false);
        type.setEnabled(false);
        category.setEnabled(false);
        active.setEnabled(false);
    }

    private void fill(ContactDto c) {
        firstName.setText(c.firstName());
        lastName.setText(c.lastName());
        email.setText(c.email());
        phone.setText(c.phoneNumber());
        address.setText(c.address());
        city.setText(c.city());
        state.setText(c.state());
        country.setText(c.country());
        zipCode.setText(c.zipCode());
        jobTitle.setText(c.jobTitle());
        company.setText(c.companyName());
        type.setSelectedItem(c.contactType());
        category.setSelectedItem(c.contactCategory());
        active.setSelected(c.active());
        notes.setText(c.notes());
    }

    private void addRow(String label, JComponent input) {
        GridBagConstraints left = new GridBagConstraints();
        left.gridx = 0;
        left.gridy = row;
        left.anchor = GridBagConstraints.LINE_END;
        left.insets = new Insets(2, 0, 2, 8);
        add(new JLabel(label), left);

        GridBagConstraints right = new GridBagConstraints();
        right.gridx = 1;
        right.gridy = row;
        right.fill = GridBagConstraints.HORIZONTAL;
        right.weightx = 1;
        right.insets = new Insets(2, 0, 2, 0);
        add(input, right);

        row++;
    }

    /** A drop-down with an empty first entry (no value) followed by the enum's values. */
    @SafeVarargs
    private static <E extends Enum<E>> JComboBox<E> enumChoice(E... values) {
        DefaultComboBoxModel<E> model = new DefaultComboBoxModel<>();
        model.addElement(null);
        for (E value : values) {
            model.addElement(value);
        }
        return new JComboBox<>(model);
    }

    private static String text(JTextField field) {
        return text(field.getText());
    }

    private static String text(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
