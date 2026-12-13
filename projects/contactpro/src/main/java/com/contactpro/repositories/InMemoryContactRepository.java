package com.contactpro.repositories;

import com.contactpro.models.Contact;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Thread-safe, in-memory {@link ContactRepository}. Ids are generated from a
 * counter owned by this instance, starting at 1. Data is lost when the
 * application stops.
 */
public class InMemoryContactRepository implements ContactRepository {

    private final Map<Integer, Contact> store = new ConcurrentHashMap<>();
    private final AtomicInteger sequence = new AtomicInteger(0);

    @Override
    public Contact save(Contact contact) {
        Objects.requireNonNull(contact, "contact must not be null");
        if (contact.isNew()) {
            contact.assignId(sequence.incrementAndGet());
        } else {
            // A contact that already has an id (e.g. read from a file) keeps the
            // counter ahead of it, so a new contact never gets the same id.
            sequence.accumulateAndGet(contact.getId(), Math::max);
        }
        store.put(contact.getId(), contact);
        return contact;
    }

    @Override
    public Optional<Contact> findById(Integer id) {
        return id == null ? Optional.empty() : Optional.ofNullable(store.get(id));
    }

    /** @return all contacts ordered by id */
    @Override
    public List<Contact> findAll() {
        return store.values().stream()
                .sorted(Comparator.comparing(Contact::getId))
                .toList();
    }

    @Override
    public boolean existsById(Integer id) {
        return id != null && store.containsKey(id);
    }

    @Override
    public boolean deleteById(Integer id) {
        return id != null && store.remove(id) != null;
    }

    @Override
    public long count() {
        return store.size();
    }
}
