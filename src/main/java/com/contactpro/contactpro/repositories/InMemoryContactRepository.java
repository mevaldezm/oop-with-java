package com.contactpro.contactpro.repositories;

import com.contactpro.contactpro.models.Contact;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Thread-safe, in-memory {@link ContactRepository}. Data is lost when the
 * application stops.
 */
public class InMemoryContactRepository implements ContactRepository {

    private final Map<Integer, Contact> store = new ConcurrentHashMap<>();

    @Override
    public Contact save(Contact contact) {
        Objects.requireNonNull(contact, "contact must not be null");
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
                .sorted(Comparator.comparingInt(Contact::getId))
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
