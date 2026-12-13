package com.contactpro.contactpro.models;

import com.contactpro.contactpro.services.ContactSequenceGenerator;

public class Contact extends Person {

    private ContactType contactType;
    private ContactCategory contactCategory;
    private String jobTitle;
    private String companyName;

    public Contact(String firstName, String lastName, String email, String phoneNumber) {
        super(ContactSequenceGenerator.getInstance().nextId(), firstName, lastName, email, phoneNumber);
    }

    public ContactType getContactType() {
        return contactType;
    }

    public void setContactType(ContactType contactType) {
        this.contactType = contactType;
    }

    public ContactCategory getContactCategory() {
        return contactCategory;
    }

    public void setContactCategory(ContactCategory contactCategory) {
        this.contactCategory = contactCategory;
    }

    public String getJobTitle() {
        return jobTitle;
    }

    public void setJobTitle(String jobTitle) {
        this.jobTitle = jobTitle;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }
}
