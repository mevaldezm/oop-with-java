package com.contactpro.contactpro.models;

public record ContactDto(
        Integer id,
        String firstName,
        String lastName,
        String email,
        String phoneNumber,
        String address,
        String city,
        String state,
        String country,
        String zipCode,
        String notes,
        boolean active,
        String jobTitle,
        String companyName,
        ContactType contactType,
        ContactCategory contactCategory) {
}
