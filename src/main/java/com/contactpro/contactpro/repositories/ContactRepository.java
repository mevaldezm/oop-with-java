package com.contactpro.contactpro.repositories;

import com.contactpro.contactpro.models.Contact;

/**
 * Storage contract for contacts. Add contact-specific queries
 * (e.g. findByEmail) here so every implementation provides them.
 */
public interface ContactRepository extends Repository<Contact, Integer> {
}
