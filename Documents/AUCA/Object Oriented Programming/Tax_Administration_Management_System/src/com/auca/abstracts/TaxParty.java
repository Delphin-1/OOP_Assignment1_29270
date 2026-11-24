package com.auca.abstracts;
import com.auca.exceptions.ValidationException;
import com.auca.interfaces.Identifiable;
import com.auca.interfaces.Validatable;
import java.time.LocalDate;
public abstract class TaxParty implements Identifiable, Validatable {
    private String partyId;
    private String firstName;
    private String lastName;
    private String email;
    private String phoneNumber;
    private LocalDate dateOfBirth;
    public TaxParty() {}
    public TaxParty(String partyId, String firstName, String lastName, String email, String phoneNumber, LocalDate dateOfBirth) {
        this.partyId = partyId; this.firstName = firstName; this.lastName = lastName;
        this.email = email; this.phoneNumber = phoneNumber; this.dateOfBirth = dateOfBirth;
    }
    
    public String getPartyId() {
        return partyId;
    }
    public void setPartyId(String partyId) {
        this.partyId = partyId;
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
    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }
    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }
    public String getDisplayName() { 
        return firstName + " " + lastName + " (" + partyId + ")"; 
    }
    public boolean isActive() { 
        return true; 
    }
    public void validate() throws ValidationException {
        if (partyId == null || partyId.trim().isEmpty() || partyId.trim().length() < 4 || partyId.trim().length() > 30) throw new ValidationException("Party ID must be 4-30 characters.");
        if (firstName == null || firstName.trim().length() < 2 || firstName.trim().length() > 60) throw new ValidationException("First name must be 2-60 characters.");
        if (lastName == null || lastName.trim().length() < 2 || lastName.trim().length() > 60) throw new ValidationException("Last name must be 2-60 characters.");
        if (email == null || email.trim().length() > 120 || !email.contains("@") || !email.contains(".")) throw new ValidationException("Email is invalid and must be <=120 characters.");
        if (phoneNumber == null || !phoneNumber.replaceFirst("^\\+", "").matches("\\d{10,15}")) throw new ValidationException("Phone must be 10-15 digits, optional leading +.");
        if (dateOfBirth == null) throw new ValidationException("Date of birth is required.");
        if (dateOfBirth.isAfter(LocalDate.now())) throw new ValidationException("Date of birth cannot be in the future.");
    }
    public void printDetails() {
        System.out.println("Party ID: " + partyId + "\nName: " + firstName + " " + lastName + "\nEmail: " + email + "\nPhone: " + phoneNumber + "\nDOB: " + dateOfBirth);
    }
    public String getSummary() { 
        return getDisplayName(); 
    }
}