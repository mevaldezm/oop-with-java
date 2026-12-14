package com.contactpro.views;

import com.contactpro.models.ContactDto;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.lang.reflect.InvocationTargetException;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;

/**
 * A ContactView that shows contacts in a desktop window, built with Swing.
 *
 * ContactController does not know this is a window: it calls the same
 * ContactView methods it calls on ConsoleContactView (polymorphism).
 *
 * Two threads are involved:
 *   - The controller runs on the main thread and calls the methods below.
 *     It waits inside promptMenu() until a button is clicked.
 *   - Swing paints the window and handles clicks on its own thread, the
 *     "event dispatch thread" (EDT). Swing components may only be used on
 *     the EDT, so the methods below pass their work to it (runOnEdt / callOnEdt).
 *
 * A click travels from the EDT to the controller through a BlockingQueue:
 * the button's listener puts a MenuOption in, promptMenu() takes it out.
 */
public class SwingContactView implements ContactView {

    private final BlockingQueue<MenuOption> actions = new LinkedBlockingQueue<>();
    private final AtomicBoolean waitingForAction = new AtomicBoolean(false);
    private volatile boolean closing = false;

    /**
     * The console only lists contacts when asked. A window should always show
     * the current list, so after a change (and at start-up) the next
     * promptMenu() answers LIST by itself. The controller does not change.
     */
    private volatile boolean refreshNeeded = true;

    private JFrame frame;
    private JTable table;
    private ContactTableModel tableModel;
    private JLabel status;

    public SwingContactView() {
        runOnEdt(this::buildWindow);
    }

    // ------------------------------------------------------------- The window

    private void buildWindow() {
        useNativeLookAndFeel();

        frame = new JFrame("ContactPro");
        frame.setIconImages(ContactIcon.images()); // replaces the default Java coffee cup
        // Closing the window is the same as clicking Quit, so the controller ends normally
        frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                closing = true;
                actions.offer(MenuOption.QUIT);
            }
        });

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(actionButton("Add", MenuOption.ADD));
        buttons.add(actionButton("View", MenuOption.VIEW));
        buttons.add(actionButton("Edit", MenuOption.EDIT));
        buttons.add(actionButton("Delete", MenuOption.DELETE));
        buttons.add(actionButton("Refresh", MenuOption.LIST));

        tableModel = new ContactTableModel();
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true); // click a column header to sort
        table.getColumnModel().getColumn(0).setMaxWidth(50);  // ID
        table.getColumnModel().getColumn(7).setMaxWidth(60);  // Active
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (SwingUtilities.isLeftMouseButton(e) && e.getClickCount() == 2) {
                    int row = table.rowAtPoint(e.getPoint());
                    if (row >= 0) {
                        table.setRowSelectionInterval(row, row);
                        offerAction(MenuOption.EDIT); // double-click a row to edit it
                    }
                }
            }
        });
        JScrollPane scroll = new JScrollPane(table);
        scroll.setPreferredSize(new Dimension(820, 320));

        status = new JLabel(" ");
        status.setBorder(BorderFactory.createEmptyBorder(4, 8, 6, 8));

        frame.add(buttons, BorderLayout.NORTH);
        frame.add(scroll, BorderLayout.CENTER);
        frame.add(status, BorderLayout.SOUTH);
        frame.pack();
        frame.setLocationRelativeTo(null); // center on screen
        frame.setVisible(true);
    }

    /**
     * Makes Swing look like the operating system's own windows (Windows,
     * macOS, GTK on Linux) instead of Swing's default "Metal" look.
     * Must run before any component is created. If it fails, Swing simply
     * keeps its default look.
     */
    private static void useNativeLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (ReflectiveOperationException | UnsupportedLookAndFeelException e) {
            // Not fatal: keep the default look and feel
        }
    }

    private JButton actionButton(String text, MenuOption option) {
        JButton button = new JButton(text);
        button.addActionListener(event -> offerAction(option));
        return button;
    }

    /** Queues one user action only while the controller is waiting at the menu. */
    private void offerAction(MenuOption option) {
        if (waitingForAction.compareAndSet(true, false)) {
            actions.offer(option);
        }
    }

    // ------------------------------------------------------------ ContactView

    @Override
    public MenuOption promptMenu() {
        if (closing) {
            return MenuOption.QUIT;
        }
        if (refreshNeeded) {
            refreshNeeded = false;
            return MenuOption.LIST;
        }
        waitingForAction.set(true);
        try {
            return actions.take(); // wait here until a button is clicked
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return null;
        } finally {
            waitingForAction.set(false);
        }
    }

    /** Uses the selected row; with no selection, asks for the id. */
    @Override
    public Integer promptContactId() {
        Integer selected = callOnEdt(this::selectedContactId, null);
        if (selected != null) {
            return selected;
        }
        while (true) {
            String text = callOnEdt(() -> JOptionPane.showInputDialog(frame,
                    "No contact selected. Contact id:", "Choose a contact",
                    JOptionPane.QUESTION_MESSAGE), null);
            if (text == null || text.isBlank()) {
                return null; // cancelled
            }
            try {
                return Integer.parseInt(text.trim());
            } catch (NumberFormatException e) {
                showError("Please type a number.");
            }
        }
    }

    @Override
    public ContactDto promptNewContact() {
        return showForm("New contact", null);
    }

    @Override
    public ContactDto promptNewContact(ContactDto initial) {
        return showForm("New contact", initial);
    }

    @Override
    public ContactDto promptContactChanges(ContactDto current) {
        return showForm("Edit contact " + current.id(), current);
    }

    @Override
    public boolean confirmDelete(ContactDto contact) {
        int choice = callOnEdt(() -> JOptionPane.showConfirmDialog(frame,
                "Delete " + fullName(contact) + " (#" + contact.id() + ")?",
                "Delete contact", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE), -1);
        return choice == JOptionPane.YES_OPTION;
    }

    @Override
    public void showContacts(List<ContactDto> contacts) {
        runOnEdt(() -> tableModel.setContacts(contacts));
    }

    @Override
    public void showContact(ContactDto contact) {
        runOnEdt(() -> {
            ContactFormPanel form = new ContactFormPanel(contact);
            form.setReadOnly();
            JOptionPane.showMessageDialog(frame, form,
                    "Contact " + contact.id(), JOptionPane.PLAIN_MESSAGE);
        });
    }

    /** Messages report a successful change, so the list is refreshed next. */
    @Override
    public void showMessage(String message) {
        refreshNeeded = true;
        runOnEdt(() -> status.setText(message));
    }

    @Override
    public void showError(String message) {
        runOnEdt(() -> JOptionPane.showMessageDialog(frame, message,
                "ContactPro", JOptionPane.ERROR_MESSAGE));
    }

    /** Closes the window. With no window left, the program can end. */
    @Override
    public void showGoodbye() {
        if (Thread.currentThread().isInterrupted()) {
            SwingUtilities.invokeLater(frame::dispose);
        } else {
            runOnEdt(frame::dispose);
        }
    }

    // ---------------------------------------------------------------- Helpers

    /** Shows the contact form in an OK/Cancel dialog. Returns null on Cancel. */
    private ContactDto showForm(String title, ContactDto current) {
        return callOnEdt(() -> {
            ContactFormPanel form = new ContactFormPanel(current);
            int choice = JOptionPane.showConfirmDialog(frame, form, title,
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (choice != JOptionPane.OK_OPTION) {
                return null;
            }
            return form.toDto(current == null ? null : current.id());
        }, null);
    }

    /** The id of the selected row, or null. Must run on the EDT. */
    private Integer selectedContactId() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            return null;
        }
        // The table may be sorted, so convert the on-screen row to the model's row
        return tableModel.getContactAt(table.convertRowIndexToModel(viewRow)).id();
    }

    private static String fullName(ContactDto c) {
        String first = c.firstName() == null ? "" : c.firstName();
        String last = c.lastName() == null ? "" : c.lastName();
        return (first + " " + last).trim();
    }

    // ------------------------------------------------------ Thread helpers

    /** Runs a task on the Swing thread and waits for it to finish. */
    private static void runOnEdt(Runnable task) {
        callOnEdt(() -> {
            task.run();
            return null;
        }, null);
    }

    /** Runs a task on the Swing thread, waits, and returns its result (or fallback if interrupted). */
    private static <T> T callOnEdt(Supplier<T> task, T fallback) {
        if (SwingUtilities.isEventDispatchThread()) {
            return task.get();
        }
        if (Thread.currentThread().isInterrupted()) {
            return fallback;
        }
        AtomicReference<T> result = new AtomicReference<>(fallback);
        try {
            SwingUtilities.invokeAndWait(() -> result.set(task.get()));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (InvocationTargetException e) {
            throw new IllegalStateException(e.getCause());
        }
        return result.get();
    }
}
