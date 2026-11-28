package com.auca.individualTaxPayer;
import com.auca.abstracts.RegisteredTaxPayer;
import com.auca.exceptions.ValidationException;
import java.math.BigDecimal;
import java.time.LocalDate;
public class IndividualTaxPayer extends RegisteredTaxPayer {
    private String nationalId;
    private String occupation;
    private String businessName;
    private LocalDate businessStartDate;
    private BigDecimal annualTurnover;
    private boolean resident;
    public IndividualTaxPayer() { 
        super(); 
    }
    public IndividualTaxPayer(String partyId, String firstName, String lastName, String email, String phoneNumber, LocalDate dateOfBirth, String tin, LocalDate registrationDate, String taxpayerStatus, String district, String sector, String taxOffice, String nationalId, String occupation, String businessName, LocalDate businessStartDate, BigDecimal annualTurnover, boolean resident) {
        super(partyId, firstName, lastName, email, phoneNumber, dateOfBirth, tin, registrationDate, taxpayerStatus, district, sector, taxOffice);
        this.nationalId = nationalId; 
        this.occupation = occupation; 
        this.businessName = businessName;
        this.businessStartDate = businessStartDate; 
        this.annualTurnover = annualTurnover; 
        this.resident = resident;
    }
    
    public String getNationalId() {
        return nationalId;
    }
    public void setNationalId(String nationalId) {
        this.nationalId = nationalId;
    }
    public String getOccupation() {
        return occupation;
    }
    public void setOccupation(String occupation) {
        this.occupation = occupation;
    }
    public String getBusinessName() {
        return businessName;
    }
    public void setBusinessName(String businessName) {
        this.businessName = businessName;
    }
    public LocalDate getBusinessStartDate() {
        return businessStartDate;
    }
    public void setBusinessStartDate(LocalDate businessStartDate) {
        this.businessStartDate = businessStartDate;
    }
    public BigDecimal getAnnualTurnover() {
        return annualTurnover;
    }
    public void setAnnualTurnover(BigDecimal annualTurnover) {
        this.annualTurnover = annualTurnover;
    }
    public boolean isResident() {
        return resident;
    }
    public void setResident(boolean resident) {
        this.resident = resident;
    }
    @Override public void validate() throws ValidationException {
        super.validate();
        if (nationalId == null || !nationalId.matches("\\d{16}")) throw new ValidationException("National ID must be exactly 16 digits.");
        if (occupation == null || occupation.trim().isEmpty()) throw new ValidationException("Occupation is required.");
        if (businessName == null || businessName.trim().isEmpty()) throw new ValidationException("Business name is required.");
        if (businessStartDate == null) throw new ValidationException("Business start date is required.");
        if (getRegistrationDate() != null && businessStartDate.isAfter(getRegistrationDate())) throw new ValidationException("Business start date must be on or before registration date.");
        if (annualTurnover == null || annualTurnover.compareTo(BigDecimal.ZERO) < 0 || annualTurnover.compareTo(new BigDecimal("999999999999.99")) > 0 || annualTurnover.scale() > 2) throw new ValidationException("Annual turnover must be >=0, <=999999999999.99, max 2 decimals.");
    }
    @Override public void printDetails() {
        super.printDetails();
        System.out.println("NationalID: " + nationalId + "\nOccupation: " + occupation + "\nBusiness: " + businessName + "\nStart: " + businessStartDate + "\nTurnover: " + annualTurnover + "\nResident: " + resident);
    }
    @Override public String getSummary() { return "Individual: " + getDisplayName() + " | TIN: " + getTin() + " | Turnover: " + annualTurnover; }
    @Override
    public String getId() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getId'");
    }
}
