package com.contactpro.contactpro.repositories;

import java.util.List;
import java.util.Optional;

/**
 * Generic storage contract. Implementations may keep data in memory,
 * a file, a database, etc. Callers should depend on this (or an
 * entity-specific sub-interface), never on a concrete implementation.
 *
 * @param <T>  entity type
 * @param <ID> id type
 */
public interface Repository<T, ID> {

    /**
     * If the entity has no id yet, the implementation assigns a new one
     * and inserts it; otherwise it replaces the stored entity with that id.
     *
     * @return the saved entity, with its id set
     */
    T save(T entity);

    Optional<T> findById(ID id);

    List<T> findAll();

    boolean existsById(ID id);

    /** @return true if an entity was removed */
    boolean deleteById(ID id);

    long count();
}
