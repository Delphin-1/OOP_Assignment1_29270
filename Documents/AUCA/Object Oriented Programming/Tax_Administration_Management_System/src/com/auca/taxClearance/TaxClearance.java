package com.auca.taxClearance;
import com.auca.interfaces.*;
import com.auca.exceptions.*;
import com.auca.abstracts.RegisteredTaxPayer;
import com.auca.revenueOfficer.RevenueOfficer;
import java.time.LocalDate;

public class TaxClearance implements Identifiable, Validatable {
    private String clearanceId;
    private RegisteredTaxPayer taxpayer;
    private LocalDate requestDate;
    private LocalDate expiryDate;
    private String status; // REQUESTED, APPROVED, REJECTED
    private RevenueOfficer approvedBy;

    public TaxClearance(String clearanceId, RegisteredTaxPayer taxpayer, LocalDate requestDate, LocalDate expiryDate, String status, RevenueOfficer approvedBy) {
        this.clearanceId = clearanceId;
        this.taxpayer = taxpayer;
        this.requestDate = requestDate;
        this.expiryDate = expiryDate;
        this.status = status;
        this.approvedBy = approvedBy;
    }

    public String getId() { 
        return clearanceId; 
    }
    public String getDisplayName() { 
        return clearanceId + " - " + taxpayer.getDisplayName(); 
    }
    public boolean isActive() { 
        return "APPROVED".equalsIgnoreCase(status) && expiryDate != null && !expiryDate.isBefore(LocalDate.now()); 
}

    public String getClearanceId() {
        return clearanceId;
    }

    public void setClearanceId(String clearanceId) {
        this.clearanceId = clearanceId;
    }

    public RegisteredTaxPayer getTaxpayer() {
        return taxpayer;
    }

    public void setTaxpayer(RegisteredTaxPayer taxpayer) {
        this.taxpayer = taxpayer;
    }

    public LocalDate getRequestDate() {
        return requestDate;
    }

    public void setRequestDate(LocalDate requestDate) {
        this.requestDate = requestDate;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(LocalDate expiryDate) {
        this.expiryDate = expiryDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public RevenueOfficer getApprovedBy() {
        return approvedBy;
    }

    public void setApprovedBy(RevenueOfficer approvedBy) {
        this.approvedBy = approvedBy;
    }

    // Clearance rule - Main passes hasOverdue / hasUnresolved from its arrays
    public void approve(RevenueOfficer officer, boolean hasOverdue, boolean hasUnresolved) throws PrerequisiteMissingException, UnauthorizedApprovalException {
        if (taxpayer == null || !taxpayer.isActive())
            throw new PrerequisiteMissingException("Clearance requires ACTIVE taxpayer");
        if (hasOverdue)
            throw new PrerequisiteMissingException("Cannot approve clearance: taxpayer has overdue unpaid obligations");
        if (hasUnresolved)
            throw new PrerequisiteMissingException("Cannot approve clearance: taxpayer has unresolved declarations");
        if (officer == null || !officer.isActive())
            throw new UnauthorizedApprovalException("Only an ACTIVE officer can approve clearance");
        if (expiryDate == null || !expiryDate.isAfter(requestDate))
            throw new PrerequisiteMissingException("Expiry must be after request date");
        this.approvedBy = officer;
        this.status = "APPROVED";
    }

    public void validate() throws ValidationException {
        if (clearanceId == null || clearanceId.trim().isEmpty())
            throw new ValidationException("Clearance ID required");
        if (taxpayer == null)
            throw new ValidationException("Taxpayer required");
        if (requestDate == null || requestDate.isAfter(LocalDate.now()))
            throw new ValidationException("Request date cannot be in the future");
        if (expiryDate == null)
            throw new ValidationException("Expiry date required");
        if (expiryDate.isBefore(requestDate) || expiryDate.equals(requestDate))
            throw new ValidationException("Expiry must be after request date");
        if (status == null || !(status.equalsIgnoreCase("REQUESTED") || status.equalsIgnoreCase("APPROVED") || status.equalsIgnoreCase("REJECTED")))
            throw new ValidationException("Status must be REQUESTED / APPROVED / REJECTED");
        if ("APPROVED".equalsIgnoreCase(status) && approvedBy == null)
            throw new ValidationException("Approved clearance must store approving officer");
    }

    public void printDetails() {
        System.out.println("Clearance: " + clearanceId + "\nTaxpayer: " + taxpayer.getSummary() + "\nRequest: " + requestDate + "\nExpiry: " + expiryDate + "\nStatus: " + status);
        System.out.println("Approved By: " + (approvedBy == null ? "None" : approvedBy.getSummary()));
    }
    public String getSummary() { return clearanceId + " - " + taxpayer.getDisplayName() + " - " + status; }
}