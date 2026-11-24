package com.auca.penalty;
import com.auca.interfaces.*;
import com.auca.exceptions.ValidationException;
import com.auca.taxObligation.TaxObligation;
import java.math.BigDecimal; 
import java.math.RoundingMode;

public class Penalty implements Identifiable, Validatable {
    private String penaltyId;
    private TaxObligation obligation;
    private String penaltyType; 
    private BigDecimal baseAmount;
    private BigDecimal penaltyRate;
    private BigDecimal penaltyAmount;

    public Penalty(String penaltyId, TaxObligation obligation, String penaltyType, BigDecimal baseAmount, BigDecimal penaltyRate, BigDecimal penaltyAmount) {
        this.penaltyId = penaltyId;
        this.obligation = obligation;
        this.penaltyType = penaltyType;
        this.baseAmount = baseAmount;
        this.penaltyRate = penaltyRate;
        this.penaltyAmount = penaltyAmount;
    }

    public String getId() { 
        return penaltyId; 
    }
    public String getDisplayName() { 
        return penaltyId + " - " + penaltyType; 
    }
    public boolean isActive() { 
        return true; 
    }

    public String getPenaltyId() {
        return penaltyId;
    }

    public void setPenaltyId(String penaltyId) {
        this.penaltyId = penaltyId;
    }

    public TaxObligation getObligation() {
        return obligation;
    }

    public void setObligation(TaxObligation obligation) {
        this.obligation = obligation;
    }

    public String getPenaltyType() {
        return penaltyType;
    }

    public void setPenaltyType(String penaltyType) {
        this.penaltyType = penaltyType;
    }

    public BigDecimal getBaseAmount() {
        return baseAmount;
    }

    public void setBaseAmount(BigDecimal baseAmount) {
        this.baseAmount = baseAmount;
    }

    public BigDecimal getPenaltyRate() {
        return penaltyRate;
    }

    public void setPenaltyRate(BigDecimal penaltyRate) {
        this.penaltyRate = penaltyRate;
    }

    public BigDecimal getPenaltyAmount() {
        return penaltyAmount;
    }

    public void setPenaltyAmount(BigDecimal penaltyAmount) {
        this.penaltyAmount = penaltyAmount;
    }

    // Fictional rule: penalty = base * rate / 100 HALF_UP, illustrative 5%
    public BigDecimal calculatePenalty() {
        if (baseAmount == null || penaltyRate == null) return BigDecimal.ZERO;
        return baseAmount.multiply(penaltyRate).divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
    }

    public void validate() throws ValidationException {
        if (penaltyId == null || penaltyId.trim().isEmpty())
            throw new ValidationException("Penalty ID required");
        if (obligation == null)
            throw new ValidationException("Obligation required");
        if (penaltyType == null || !(penaltyType.equalsIgnoreCase("LATE_FILING") || penaltyType.equalsIgnoreCase("LATE_PAYMENT")))
            throw new ValidationException("Penalty type must be LATE_FILING / LATE_PAYMENT");
        if (baseAmount == null || baseAmount.compareTo(BigDecimal.ZERO) < 0)
            throw new ValidationException("Base amount cannot be negative");
        if (penaltyRate == null || penaltyRate.compareTo(BigDecimal.ZERO) < 0 || penaltyRate.compareTo(new BigDecimal("100")) > 0)
            throw new ValidationException("Penalty rate must be 0-100");
        if (penaltyAmount == null || penaltyAmount.compareTo(BigDecimal.ZERO) < 0)
            throw new ValidationException("Penalty amount cannot be negative");
        if (penaltyAmount.compareTo(calculatePenalty()) != 0)
            throw new ValidationException("Penalty amount must be base * rate / 100 = " + calculatePenalty());
    }

    public void printDetails() {
        System.out.println("Penalty: " + penaltyId + "\nObligation: " + obligation.getObligationId() + "\nType: " + penaltyType);
        System.out.println("Base: " + baseAmount + "\nRate: " + penaltyRate + "% Penalty: " + penaltyAmount);
    }
    public String getSummary() { 
        return penaltyId + " - " + penaltyType + " - " + penaltyAmount; 
    }
}