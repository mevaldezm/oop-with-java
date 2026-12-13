package com.contactpro.contactpro.services;

import com.contactpro.contactpro.models.Contact;
import com.contactpro.contactpro.models.ContactDto;
import com.contactpro.contactpro.repositories.ContactRepository;

import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Business operations for contacts. Works with {@link ContactDto}s so callers
 * never handle {@link Contact} entities directly, and depends only on the
 * {@link ContactRepository} interface so any storage implementation can be used.
 */
public class ContactService {

    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private final ContactRepository repository;

    public ContactService(ContactRepository repository) {
        this.repository = Objects.requireNonNull(repository, "repository must not be null");
    }

    /**
     * Creates a contact. Any id in the DTO is ignored; the repository assigns one.
     *
     * @return the created contact, including its new id
     * @throws IllegalArgumentException if the data is invalid
     */
    public ContactDto create(ContactDto dto) {
        validate(dto);
        Contact contact = ContactMapper.toNewEntity(dto);
        return ContactMapper.toDto(repository.save(contact));
    }

    public Optional<ContactDto> findById(int id) {
        return repository.findById(id).map(ContactMapper::toDto);
    }

    /** @return all contacts ordered by id */
    public List<ContactDto> findAll() {
        return repository.findAll().stream().map(ContactMapper::toDto).toList();
    }

    /**
     * Replaces every editable field of an existing contact. Any id in the DTO is ignored.
     *
     * @return the updated contact
     * @throws ContactNotFoundException if no contact has that id
     * @throws IllegalArgumentException if the data is invalid
     */
    public ContactDto update(int id, ContactDto dto) {
        validate(dto);
        Contact contact = repository.findById(id).orElseThrow(() -> new ContactNotFoundException(id));
        ContactMapper.copyEditableFields(dto, contact);
        contact.setUpdatedAt(new Date());
        return ContactMapper.toDto(repository.save(contact));
    }

    /** @throws ContactNotFoundException if no contact has that id */
    public void delete(int id) {
        if (!repository.deleteById(id)) {
            throw new ContactNotFoundException(id);
        }
    }

    private static void validate(ContactDto dto) {
        if (dto == null) {
            throw new IllegalArgumentException("contact data is required");
        }
        if (isBlank(dto.firstName())) {
            throw new IllegalArgumentException("firstName is required");
        }
        if (isBlank(dto.lastName())) {
            throw new IllegalArgumentException("lastName is required");
        }
        if (!isBlank(dto.email()) && !EMAIL.matcher(dto.email()).matches()) {
            throw new IllegalArgumentException("email is not valid: " + dto.email());
        }
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
