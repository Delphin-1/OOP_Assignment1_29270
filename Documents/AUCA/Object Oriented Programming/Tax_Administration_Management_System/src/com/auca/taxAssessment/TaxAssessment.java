package com.auca.taxAssessment;
import com.auca.interfaces.*;
import com.auca.exceptions.*;
import com.auca.taxDeclaration.TaxDeclaration;
import java.time.LocalDate; 
import java.math.BigDecimal;

public class TaxAssessment implements Identifiable, Validatable {
    private String assessmentId;
    private TaxDeclaration declaration;
    private BigDecimal assessedTax;
    private BigDecimal adjustmentAmount;
    private LocalDate assessmentDate;
    private String status; // DRAFT, CONFIRMED, CANCELLED

    public TaxAssessment(String assessmentId, TaxDeclaration declaration, BigDecimal assessedTax, BigDecimal adjustmentAmount, LocalDate assessmentDate, String status) {
        this.assessmentId = assessmentId;
        this.declaration = declaration;
        this.assessedTax = assessedTax;
        this.adjustmentAmount = adjustmentAmount;
        this.assessmentDate = assessmentDate;
        this.status = status;
    }

    public String getId() { 
        return assessmentId; 
    }
    public String getDisplayName() { 
        return assessmentId + " - " + declaration.getDeclarationId(); 
    }
    public boolean isActive() { 
        return !"CANCELLED".equalsIgnoreCase(status); 
}

    public String getAssessmentId() {
        return assessmentId;
    }

    public void setAssessmentId(String assessmentId) {
        this.assessmentId = assessmentId;
    }

    public TaxDeclaration getDeclaration() {
        return declaration;
    }

    public void setDeclaration(TaxDeclaration declaration) {
        this.declaration = declaration;
    }

    public BigDecimal getAssessedTax() {
        return assessedTax;
    }

    public void setAssessedTax(BigDecimal assessedTax) {
        this.assessedTax = assessedTax;
    }

    public BigDecimal getAdjustmentAmount() {
        return adjustmentAmount;
    }

    public void setAdjustmentAmount(BigDecimal adjustmentAmount) {
        this.adjustmentAmount = adjustmentAmount;
    }

    public LocalDate getAssessmentDate() {
        return assessmentDate;
    }

    public void setAssessmentDate(LocalDate assessmentDate) {
        this.assessmentDate = assessmentDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public BigDecimal getTotal() {
        BigDecimal a = assessedTax == null ? BigDecimal.ZERO : assessedTax;
        BigDecimal adj = adjustmentAmount == null ? BigDecimal.ZERO : adjustmentAmount;
        return a.add(adj);
    }

    public void changeStatus(String newStatus) throws InvalidStatusTransitionException {
        if (status.equalsIgnoreCase("CANCELLED"))
            throw new InvalidStatusTransitionException("CANCELLED assessment cannot change status");
        if (status.equalsIgnoreCase("CONFIRMED") && newStatus.equalsIgnoreCase("DRAFT"))
            throw new InvalidStatusTransitionException("CONFIRMED cannot go back to DRAFT");
        if (!(newStatus.equalsIgnoreCase("DRAFT") || newStatus.equalsIgnoreCase("CONFIRMED") || newStatus.equalsIgnoreCase("CANCELLED")))
            throw new InvalidStatusTransitionException("Status must be DRAFT / CONFIRMED / CANCELLED");
        this.status = newStatus;
    }

    public void validate() throws ValidationException {
        if (assessmentId == null || assessmentId.trim().isEmpty())
            throw new ValidationException("Assessment ID required");
        if (declaration == null)
            throw new ValidationException("Declaration required - file declaration first");
        if ("REJECTED".equalsIgnoreCase(declaration.getStatus()))
            throw new ValidationException("Rejected declaration cannot be assessed");
        if (assessedTax == null || assessedTax.compareTo(BigDecimal.ZERO) < 0)
            throw new ValidationException("Assessed tax cannot be negative");
        if (adjustmentAmount == null)
            throw new ValidationException("Adjustment amount required (use 0 if none)");
        if (getTotal().compareTo(BigDecimal.ZERO) < 0)
            throw new ValidationException("Assessment total cannot be negative");
        if (assessmentDate == null || assessmentDate.isAfter(LocalDate.now()))
            throw new ValidationException("Assessment date cannot be in the future");
        if (status == null || !(status.equalsIgnoreCase("DRAFT") || status.equalsIgnoreCase("CONFIRMED") || status.equalsIgnoreCase("CANCELLED")))
            throw new ValidationException("Status must be DRAFT / CONFIRMED / CANCELLED");
    }

    public void printDetails() {
        System.out.println("Assessment: " + assessmentId + "\nDeclaration: " + declaration.getDeclarationId() + "\nDate: " + assessmentDate + "\nStatus: " + status);
        System.out.println("Assessed: " + assessedTax + "\nAdjustment: " + adjustmentAmount + "\nTotal: " + getTotal());
    }
    public String getSummary() { 
        return assessmentId + " - Total: " + getTotal() + " - " + status; 
    }
}