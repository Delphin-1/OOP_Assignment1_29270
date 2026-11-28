package com.auca.taxPayment;
import com.auca.interfaces.*;
import com.auca.exceptions.*;
import com.auca.taxAssessment.TaxAssessment;
import java.time.LocalDate; import java.math.BigDecimal;

public class TaxPayment implements Identifiable, Validatable {
    private String paymentId;
    private TaxAssessment assessment;
    private String paymentReference;
    private BigDecimal amount;
    private LocalDate paymentDate;
    private String paymentMethod; 

    public TaxPayment(String paymentId, TaxAssessment assessment, String paymentReference, BigDecimal amount, LocalDate paymentDate, String paymentMethod) {
        this.paymentId = paymentId;
        this.assessment = assessment;
        this.paymentReference = paymentReference;
        this.amount = amount;
        this.paymentDate = paymentDate;
        this.paymentMethod = paymentMethod;
    }

    public String getId() { 
        return paymentId; 
    }
    public String getDisplayName() { 
        return paymentId + " - Ref: " + paymentReference; 
    }
    public boolean isActive() { 
        return true; 
    }

    public String getPaymentId() { 
        return paymentId; 
    }
    public TaxAssessment getAssessment() { 
        return assessment; 
    }
    public String getPaymentReference() { 
        return paymentReference; 
    }
    public BigDecimal getAmount() { 
        return amount; 
    }
    public LocalDate getPaymentDate() { 
        return paymentDate; 
    }
    public String getPaymentMethod() { 
        return paymentMethod; 
    }

    public void setPaymentId(String paymentId) { 
        this.paymentId = paymentId; 
    }
    public void setAssessment(TaxAssessment assessment) { 
        this.assessment = assessment; 
    }
    public void setPaymentReference(String paymentReference) { 
        this.paymentReference = paymentReference; 
    }
    public void setAmount(BigDecimal amount) { 
        this.amount = amount; 
    }
    public void setPaymentDate(LocalDate paymentDate) {
        this.paymentDate = paymentDate; 
    }
    public void setPaymentMethod(String paymentMethod) { 
        this.paymentMethod = paymentMethod; 
    }

    public void validate() throws ValidationException, OverpaymentException {
        if (paymentId == null || paymentId.trim().isEmpty())
            throw new ValidationException("Payment ID required");
        if (assessment == null)
            throw new ValidationException("Assessment required");
        if (!"CONFIRMED".equalsIgnoreCase(assessment.getStatus()))
            throw new ValidationException("Payments require CONFIRMED assessment. Current: " + assessment.getStatus());
        if (paymentReference == null || paymentReference.trim().isEmpty())
            throw new ValidationException("Payment reference required");
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0)
            throw new ValidationException("Payment amount must be > 0");
        if (paymentDate == null || paymentDate.isAfter(LocalDate.now()))
            throw new ValidationException("Payment date cannot be in the future");
        if (paymentMethod == null || !(paymentMethod.equalsIgnoreCase("CASH") || paymentMethod.equalsIgnoreCase("BANK") || paymentMethod.equalsIgnoreCase("MOMO") || paymentMethod.equalsIgnoreCase("CARD")))
            throw new ValidationException("Payment method must be CASH / BANK / MOMO / CARD");
        if (amount.compareTo(assessment.getTotal()) > 0)
            throw new OverpaymentException("Payment " + amount + " exceeds assessment total " + assessment.getTotal());
    }

    public void printDetails() {
        System.out.println("Payment: " + paymentId + "\nAssessment: " + assessment.getAssessmentId() + "\nRef: " + paymentReference);
        System.out.println("Amount: " + amount + "\nDate: " + paymentDate + "\nMethod: " + paymentMethod);
    }
    public String getSummary() { 
        return paymentId + " - " + paymentReference + " - " + amount; 
    }
}
