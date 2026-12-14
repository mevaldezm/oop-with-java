package com.contactpro.controllers;

import com.contactpro.models.ContactDto;
import com.contactpro.views.ContactView;
import com.contactpro.views.MenuOption;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * A fake ContactView for tests: answers come from pre-loaded queues and
 * everything shown is recorded. It proves the controller works without any
 * real UI, which is exactly why the controller depends on an interface.
 */
class ScriptedContactView implements ContactView {

    final Deque<MenuOption> menuChoices = new ArrayDeque<>();
    final Deque<Integer> ids = new ArrayDeque<>();
    final Deque<ContactDto> newContacts = new ArrayDeque<>();
    final Deque<ContactDto> changes = new ArrayDeque<>();
    final Deque<Boolean> deleteConfirmations = new ArrayDeque<>();

    final List<List<ContactDto>> shownLists = new ArrayList<>();
    final List<ContactDto> shownContacts = new ArrayList<>();
    final List<ContactDto> retriedNewContacts = new ArrayList<>();
    final List<ContactDto> editedContacts = new ArrayList<>();
    final List<String> messages = new ArrayList<>();
    final List<String> errors = new ArrayList<>();
    boolean goodbyeShown;

    @Override
    public MenuOption promptMenu() {
        return menuChoices.poll();
    }

    @Override
    public Integer promptContactId() {
        return ids.poll();
    }

    @Override
    public ContactDto promptNewContact() {
        return newContacts.poll();
    }

    @Override
    public ContactDto promptNewContact(ContactDto initial) {
        retriedNewContacts.add(initial);
        return newContacts.poll();
    }

    @Override
    public ContactDto promptContactChanges(ContactDto current) {
        editedContacts.add(current);
        return changes.poll();
    }

    @Override
    public boolean confirmDelete(ContactDto contact) {
        Boolean answer = deleteConfirmations.poll();
        return answer != null && answer;
    }

    @Override
    public void showContacts(List<ContactDto> contacts) {
        shownLists.add(contacts);
    }

    @Override
    public void showContact(ContactDto contact) {
        shownContacts.add(contact);
    }

    @Override
    public void showMessage(String message) {
        messages.add(message);
    }

    @Override
    public void showError(String message) {
        errors.add(message);
    }

    @Override
    public void showGoodbye() {
        goodbyeShown = true;
    }
}
