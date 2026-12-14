package com.contactpro.models;

import java.time.Instant;

/**
 * Common attributes shared by every kind of person in the application.
 *
 * Declared {@code abstract} because the app only deals with concrete kinds of
 * person (currently {@link Contact}, and ready for future subclasses such as
 * {@code Customer} or {@code Employee}).
 */
public abstract class Person {
    /** Assigned by the repository on first save; null until then. */
    private Integer id;
    private String firstName;
    private String lastName;
    private String email;
    private String phoneNumber;
    private String notes;
    private Instant createdAt;
    private Instant updatedAt;
    private boolean active;

    protected Person(String firstName, String lastName, String email, String phoneNumber) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.createdAt = Instant.now();
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }

    /** @return the id, or null if this person has not been saved yet */
    public Integer getId() {
        return id;
    }

    /** @return true if this person has not been saved yet (has no id) */
    public boolean isNew() {
        return id == null;
    }

    /**
     * Sets the id once. Intended for repository implementations only.
     *
     * @throws IllegalStateException if an id has already been assigned
     */
    public void assignId(int id) {
        if (this.id != null) {
            throw new IllegalStateException("id already assigned: " + this.id);
        }
        this.id = id;
    }
}
