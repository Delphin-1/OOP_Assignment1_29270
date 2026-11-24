package com.auca.taxObligation;
import com.auca.interfaces.*;
import com.auca.exceptions.*;
import com.auca.abstracts.RegisteredTaxPayer;
import com.auca.taxType.TaxType;
import java.time.LocalDate;

public class TaxObligation implements Identifiable, Validatable {
    private String obligationId;
    private RegisteredTaxPayer taxpayer;
    private TaxType taxType;
    private LocalDate periodStart;
    private LocalDate periodEnd;
    private LocalDate dueDate;

    public TaxObligation(String obligationId, RegisteredTaxPayer taxpayer, TaxType taxType, LocalDate periodStart, LocalDate periodEnd, LocalDate dueDate) {
        this.obligationId = obligationId;
        this.taxpayer = taxpayer;
        this.taxType = taxType;
        this.periodStart = periodStart;
        this.periodEnd = periodEnd;
        this.dueDate = dueDate;
    }

    public String getId() { 
        return obligationId; 
    }
    public String getDisplayName() { 
        return obligationId + " - " + taxpayer.getDisplayName() + " - " + taxType.getTaxCode(); 
    }
    public boolean isActive() { 
        return taxpayer != null && taxpayer.isActive() && taxType != null && taxType.isActive(); 
    }

    public String getObligationId() {
        return obligationId;
    }

    public void setObligationId(String obligationId) {
        this.obligationId = obligationId;
    }

    public RegisteredTaxPayer getTaxpayer() {
        return taxpayer;
    }

    public void setTaxpayer(RegisteredTaxPayer taxpayer) {
        this.taxpayer = taxpayer;
    }

    public TaxType getTaxType() {
        return taxType;
    }

    public void setTaxType(TaxType taxType) {
        this.taxType = taxType;
    }

    public LocalDate getPeriodStart() {
        return periodStart;
    }

    public void setPeriodStart(LocalDate periodStart) {
        this.periodStart = periodStart;
    }

    public LocalDate getPeriodEnd() {
        return periodEnd;
    }

    public void setPeriodEnd(LocalDate periodEnd) {
        this.periodEnd = periodEnd;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public void validate() throws ValidationException, InvalidTaxPeriodException {
        if (obligationId == null || obligationId.trim().isEmpty())
            throw new ValidationException("Obligation ID required");
        if (taxpayer == null)
            throw new ValidationException("Taxpayer is required - register taxpayer first");
        if (!taxpayer.isActive())
            throw new ValidationException("Taxpayer must be ACTIVE");
        if (taxType == null)
            throw new ValidationException("TaxType is required - register TaxType first");
        if (!taxType.isActive())
            throw new ValidationException("TaxType must be ACTIVE");
        if (periodStart == null || periodEnd == null || dueDate == null)
            throw new ValidationException("Period start, period end and due date are required");
        // Period rules throw their own exception
        if (periodStart.isAfter(periodEnd))
            throw new InvalidTaxPeriodException("Period start must be on or before period end");
        if (dueDate.isBefore(periodEnd))
            throw new InvalidTaxPeriodException("Due date must not precede period end");
    }

    public void printDetails() {
        System.out.println("Obligation: " + obligationId + "\nTaxpayer: " + taxpayer.getSummary() + "\nTaxType: " + taxType.getSummary());
        System.out.println("Period: " + periodStart + " to " + periodEnd + "\nDue: " + dueDate);
    }
    public String getSummary() { return obligationId + " - " + taxType.getTaxCode() + " - " + periodStart + " to " + periodEnd; }
}