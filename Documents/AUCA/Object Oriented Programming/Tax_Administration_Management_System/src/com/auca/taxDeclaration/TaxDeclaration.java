package com.auca.taxDeclaration;
import com.auca.taxObligation.TaxObligation;
import com.auca.interfaces.*;
import com.auca.exceptions.*;
import java.math.*;
import java.time.LocalDate;
public class TaxDeclaration implements Identifiable, Validatable {
    private String declarationId;
    private TaxObligation obligation;
    private LocalDate filingDate;
    private BigDecimal taxableAmount;
    private BigDecimal declaredTax;
    private String status; 
    public TaxDeclaration(String id,TaxObligation ob,LocalDate filing,BigDecimal taxable,BigDecimal declared,String status){
        this.declarationId=id; 
        this.obligation=ob; 
        this.filingDate=filing; 
        this.taxableAmount=taxable; 
        this.declaredTax=declared; 
        this.status=status;
    }
    public String getId(){
        return declarationId;
    }
    public String getDisplayName(){
        return "Declaration "+declarationId;
    }
    public boolean isActive(){
        return !"REJECTED".equalsIgnoreCase(status);
    }
    public BigDecimal expectedTax(){
        if(obligation==null||obligation.getTaxType()==null) return BigDecimal.ZERO;
        return taxableAmount.multiply(obligation.getTaxType().getRate()).divide(new BigDecimal("100"),2,RoundingMode.HALF_UP);
    }
    public boolean isLate(){ 
        return filingDate!=null && obligation!=null && filingDate.isAfter(obligation.getDueDate()); 
    }
    public void validate() throws ValidationException {
        if(declarationId==null||declarationId.trim().isEmpty()) throw new ValidationException("Declaration ID required");
        if(obligation==null) throw new ValidationException("Obligation not found");
        if(filingDate==null||filingDate.isAfter(LocalDate.now())) throw new ValidationException("Filing date cannot be future");
        if(taxableAmount==null||taxableAmount.compareTo(BigDecimal.ZERO)<0) throw new ValidationException("Taxable amount cannot be negative");
        if(declaredTax==null||declaredTax.compareTo(BigDecimal.ZERO)<0) throw new ValidationException("Declared tax cannot be negative");
        BigDecimal expected = expectedTax();
        if(declaredTax.subtract(expected).abs().compareTo(new BigDecimal("0.01"))>0) throw new ValidationException("Declared tax "+declaredTax+" != expected "+expected+" (diff > 0.01)");
    }
    public void printDetails(){
        System.out.println(getSummary());
    }
    public String getSummary(){
        return declarationId+"\nObligation:"+obligation.getObligationId()+"\nFiling:"+filingDate+"\nTaxable:"+taxableAmount+"\nDeclared:"+declaredTax+"\nExpected:"+expectedTax()+"\nStatus:"+status+(isLate()?" | LATE":"");
    }
    public String getDeclarationId() {
        return declarationId;
    }
    public void setDeclarationId(String declarationId) {
        this.declarationId = declarationId;
    }
    public TaxObligation getObligation() {
        return obligation;
    }
    public void setObligation(TaxObligation obligation) {
        this.obligation = obligation;
    }
    public LocalDate getFilingDate() {
        return filingDate;
    }
    public void setFilingDate(LocalDate filingDate) {
        this.filingDate = filingDate;
    }
    public BigDecimal getTaxableAmount() {
        return taxableAmount;
    }
    public void setTaxableAmount(BigDecimal taxableAmount) {
        this.taxableAmount = taxableAmount;
    }
    public BigDecimal getDeclaredTax() {
        return declaredTax;
    }
    public void setDeclaredTax(BigDecimal declaredTax) {
        this.declaredTax = declaredTax;
    }
    public String getStatus() {
        return status;
    }
    public void setStatus(String status) {
        this.status = status;
    }
}
    
    
