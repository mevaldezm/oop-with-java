package com.contactpro.models;

public record ContactDto(
        Integer id,
        String firstName,
        String lastName,
        String email,
        String phoneNumber,
        String notes,
        boolean active,
        String jobTitle,
        String companyName,
        ContactType contactType,
        ContactCategory contactCategory) {
}
