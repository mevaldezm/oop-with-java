package com.contactpro.views;

import com.contactpro.models.ContactDto;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

/**
 * Feeds contacts to a Swing JTable.
 *
 * A JTable does not store data itself: it asks its "table model" how many
 * rows and columns there are and what goes in each cell. This class answers
 * those questions from a list of ContactDto.
 */
class ContactTableModel extends AbstractTableModel {

    private static final long serialVersionUID = 1L;

    private static final String[] COLUMNS = {
            "ID", "Name", "Email", "Phone", "Company", "Type", "Category", "Active"
    };

    private transient List<ContactDto> contacts = new ArrayList<>();

    void setContacts(List<ContactDto> contacts) {
        this.contacts = new ArrayList<>(contacts);
        fireTableDataChanged(); // tells the JTable to redraw
    }

    ContactDto getContactAt(int row) {
        return contacts.get(row);
    }

    @Override
    public int getRowCount() {
        return contacts.size();
    }

    @Override
    public int getColumnCount() {
        return COLUMNS.length;
    }

    @Override
    public String getColumnName(int column) {
        return COLUMNS[column];
    }

    @Override
    public Class<?> getColumnClass(int column) {
        return switch (column) {
            case 0 -> Integer.class;  // numbers sort and align as numbers
            case 7 -> Boolean.class;  // shown as a check box
            default -> String.class;
        };
    }

    @Override
    public Object getValueAt(int row, int column) {
        ContactDto c = contacts.get(row);
        return switch (column) {
            case 0 -> c.id();
            case 1 -> (orEmpty(c.firstName()) + " " + orEmpty(c.lastName())).trim();
            case 2 -> orEmpty(c.email());
            case 3 -> orEmpty(c.phoneNumber());
            case 4 -> orEmpty(c.companyName());
            case 5 -> orEmpty(c.contactType());
            case 6 -> orEmpty(c.contactCategory());
            case 7 -> c.active();
            default -> throw new IllegalArgumentException("No column " + column);
        };
    }

    private static String orEmpty(Object value) {
        return value == null ? "" : value.toString();
    }
}
