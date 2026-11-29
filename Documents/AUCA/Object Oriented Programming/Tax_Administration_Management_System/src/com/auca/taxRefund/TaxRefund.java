package com.auca.taxRefund;
import com.auca.interfaces.*;
import com.auca.exceptions.*;
import com.auca.abstracts.RegisteredTaxPayer;
import com.auca.taxAssessment.TaxAssessment;
import java.time.LocalDate; import java.math.BigDecimal;

public class TaxRefund implements Identifiable, Validatable {
    private String refundId;
    private RegisteredTaxPayer taxpayer;
    private TaxAssessment assessment;
    private BigDecimal requestedAmount;
    private LocalDate requestDate;
    private String status; 

    public TaxRefund(String refundId, RegisteredTaxPayer taxpayer, TaxAssessment assessment, BigDecimal requestedAmount, LocalDate requestDate, String status) {
        this.refundId = refundId;
        this.taxpayer = taxpayer;
        this.assessment = assessment;
        this.requestedAmount = requestedAmount;
        this.requestDate = requestDate;
        this.status = status;
    }

    public String getId() { return refundId; }
    public String getDisplayName() { return refundId + " - " + taxpayer.getDisplayName(); }
    public boolean isActive() { return "REQUESTED".equalsIgnoreCase(status) || "APPROVED".equalsIgnoreCase(status); }

    public String getRefundId() { 
        return refundId; 
    }
    public RegisteredTaxPayer getTaxpayer() { 
        return taxpayer; 
    }
    public TaxAssessment getAssessment() { 
        return assessment; 
    }
    public BigDecimal getRequestedAmount() { 
        return requestedAmount; 
    }
    public LocalDate getRequestDate() { 
        return requestDate; 
    }
    public String getStatus() { 
        return status; 
    }

    public void setRefundId(String refundId) { 
        this.refundId = refundId; 
    }
    public void setTaxpayer(RegisteredTaxPayer taxpayer) { 
        this.taxpayer = taxpayer; 
    }
    public void setAssessment(TaxAssessment assessment) { 
        this.assessment = assessment; 
    }
    public void setRequestedAmount(BigDecimal requestedAmount) { 
        this.requestedAmount = requestedAmount; 
    }
    public void setRequestDate(LocalDate requestDate) { 
        this.requestDate = requestDate; 
    }
    public void setStatus(String status) { 
        this.status = status; 
    }

    public void approve(com.auca.revenueOfficer.RevenueOfficer officer, BigDecimal overpayment) throws UnauthorizedApprovalException, OverpaymentException {
        if (officer == null || !officer.isActive())
            throw new UnauthorizedApprovalException("Only an ACTIVE officer can approve refund");
        if (requestedAmount.compareTo(officer.getApprovalLimit()) > 0)
            throw new UnauthorizedApprovalException("Refund " + requestedAmount + " exceeds officer limit " + officer.getApprovalLimit());
        if (overpayment == null || overpayment.compareTo(BigDecimal.ZERO) <= 0)
            throw new OverpaymentException("Refund requires verified overpayment. Overpayment: " + overpayment);
        if (requestedAmount.compareTo(overpayment) > 0)
            throw new OverpaymentException("Refund " + requestedAmount + " exceeds overpayment " + overpayment);
        this.status = "APPROVED";
    }

    public void validate() throws ValidationException {
        if (refundId == null || refundId.trim().isEmpty())
            throw new ValidationException("Refund ID required");
        if (taxpayer == null)
            throw new ValidationException("Taxpayer required");
        if (assessment == null)
            throw new ValidationException("Assessment required - refund needs supporting assessment");
        if (requestedAmount == null || requestedAmount.compareTo(BigDecimal.ZERO) <= 0)
            throw new ValidationException("Requested amount must be > 0");
        if (requestDate == null || requestDate.isAfter(LocalDate.now()))
            throw new ValidationException("Request date cannot be in the future");
        if (status == null || !(status.equalsIgnoreCase("REQUESTED") || status.equalsIgnoreCase("APPROVED") || status.equalsIgnoreCase("REJECTED")))
            throw new ValidationException("Status must be REQUESTED / APPROVED / REJECTED");
    }

    public void printDetails() {
        System.out.println("Refund: " + refundId + "\nTaxpayer: " + taxpayer.getSummary() + "\nAssessment: " + assessment.getAssessmentId());
        System.out.println("Requested: " + requestedAmount + "\nDate: " + requestDate + "\nStatus: " + status);
    }
    public String getSummary() { 
        return refundId + " - " + requestedAmount + " - " + status; 
    }
}
