package com.contactpro.contactpro.models;
enum ContactType{
    HOME,
    WORK
}
enum ContactCategory{
    CUSTOMER,
    SUPPLIER,
    CONTACT
}

public class Contact extends Person {

    private ContactType contactType;
    private ContactCategory contactCategory;
    private String jobTitle;
    private String CompanyName;

    public Contact(String firstName, String lastName, String email, String phoneNumber) {
        super(firstName, lastName, email, phoneNumber);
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
        return CompanyName;
    }

    public void setCompanyName(String companyName) {
        CompanyName = companyName;
    }
}
