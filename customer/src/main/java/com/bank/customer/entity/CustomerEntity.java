package com.bank.customer.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "customer")
public class CustomerEntity {

    @Id
    @Column(length = 10)
    private String customerId;  // 10-digit String customerId

    private String title;
    private String firstName;
    private String middleName;
    private String lastName;
    private String dob;
    private String mobile;
    private String email;
    private String address;
    private String pan;
    private String aadhar;
    private Boolean indianCitizen;
    private String password;
    private String nomineePresent;
    private String nomineeRelation;
    private String nomineeName;
    private String nomineeContact;

    // Getters and setters

    public String getCustomerId() {
        return customerId;
    }
    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    public String getTitle() {
        return title;
    }
    public void setTitle(String title) {
        this.title = title;
    }

    public String getFirstName() {
        return firstName;
    }
    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getMiddleName() {
        return middleName;
    }
    public void setMiddleName(String middleName) {
        this.middleName = middleName;
    }

    public String getLastName() {
        return lastName;
    }
    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getDob() {
        return dob;
    }
    public void setDob(String dob) {
        this.dob = dob;
    }

    public String getMobile() {
        return mobile;
    }
    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public String getEmail() {
        return email;
    }
    public void setEmail(String email) {
        this.email = email;
    }

    public String getAddress() {
        return address;
    }
    public void setAddress(String address) {
        this.address = address;
    }

    public String getPan() {
        return pan;
    }
    public void setPan(String pan) {
        this.pan = pan;
    }

    public String getAadhar() {
        return aadhar;
    }
    public void setAadhar(String aadhar) {
        this.aadhar = aadhar;
    }

    public Boolean getIndianCitizen() {
        return indianCitizen;
    }
    public void setIndianCitizen(Boolean indianCitizen) {
        this.indianCitizen = indianCitizen;
    }

    public String getPassword() {
        return password;
    }
    public void setPassword(String password) {
        this.password = password;
    }

    public String getNomineePresent() {
        return nomineePresent;
    }
    public void setNomineePresent(String nomineePresent) {
        this.nomineePresent = nomineePresent;
    }

    public String getNomineeRelation() {
        return nomineeRelation;
    }
    public void setNomineeRelation(String nomineeRelation) {
        this.nomineeRelation = nomineeRelation;
    }

    public String getNomineeName() {
        return nomineeName;
    }
    public void setNomineeName(String nomineeName) {
        this.nomineeName = nomineeName;
    }

    public String getNomineeContact() {
        return nomineeContact;
    }
    public void setNomineeContact(String nomineeContact) {
        this.nomineeContact = nomineeContact;
    }
}
