package com.contactpro.services;

import com.contactpro.models.Contact;
import com.contactpro.models.ContactDto;
import com.contactpro.repositories.ContactRepository;

import java.time.Instant;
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

    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@.\\s]+(\\.[^@.\\s]+)+$");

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
        ContactDto normalized = validateAndNormalize(dto);
        Contact contact = ContactMapper.toNewEntity(normalized);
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
        ContactDto normalized = validateAndNormalize(dto);
        Contact existing = repository.findById(id).orElseThrow(() -> new ContactNotFoundException(id));
        Contact updated = ContactMapper.toUpdatedEntity(existing, normalized);
        updated.setUpdatedAt(Instant.now());
        return ContactMapper.toDto(repository.save(updated));
    }

    /** @throws ContactNotFoundException if no contact has that id */
    public void delete(int id) {
        if (!repository.deleteById(id)) {
            throw new ContactNotFoundException(id);
        }
    }

    private static ContactDto validateAndNormalize(ContactDto dto) {
        if (dto == null) {
            throw new IllegalArgumentException("contact data is required");
        }
        if (isBlank(dto.firstName())) {
            throw new IllegalArgumentException("firstName is required");
        }
        if (isBlank(dto.lastName())) {
            throw new IllegalArgumentException("lastName is required");
        }
        String firstName = dto.firstName().trim();
        String lastName = dto.lastName().trim();
        String email = isBlank(dto.email()) ? null : dto.email().trim();
        if (email != null && !EMAIL.matcher(email).matches()) {
            throw new IllegalArgumentException("email is not valid: " + email);
        }
        return new ContactDto(
                dto.id(), firstName, lastName, email, dto.phoneNumber(),
                dto.notes(), dto.active(), dto.jobTitle(), dto.companyName(),
                dto.contactType(), dto.contactCategory());
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
