package com.auca.taxType;
import com.auca.interfaces.*;
import com.auca.exceptions.ValidationException;
import java.math.BigDecimal;
public class TaxType implements Identifiable, Validatable {
    private String taxTypeId;
    private String taxCode;
    private String taxName;
    private BigDecimal rate;
    private String filingFrequency;
    private boolean active;
    public TaxType(String id,String code,String name,BigDecimal rate,String freq,boolean active){
        this.taxTypeId=id; 
        this.taxCode=code; 
        this.taxName=name; 
        this.rate=rate; 
        this.filingFrequency=freq; 
        this.active=active;
    }
    public String getId(){
        return taxTypeId;
    }
    public String getDisplayName(){
        return taxName+" ("+taxCode+")";
    }
    public boolean isActive(){
        return active;
    }
    public void validate() throws ValidationException {
        if(taxTypeId==null||taxTypeId.trim().isEmpty()) throw new ValidationException("TaxType ID required");
        if(taxCode==null||taxCode.trim().isEmpty()) throw new ValidationException("Tax code required");
        if(rate==null||rate.compareTo(BigDecimal.ZERO)<0||rate.compareTo(new BigDecimal("100"))>0) throw new ValidationException("Rate must be 0-100");
        if(!(filingFrequency.equalsIgnoreCase("MONTHLY")||filingFrequency.equalsIgnoreCase("QUARTERLY")||filingFrequency.equalsIgnoreCase("ANNUAL"))) throw new ValidationException("Frequency must be MONTHLY, QUARTERLY or ANNUAL");
    }
    public void printDetails(){
        System.out.println(getSummary());
    }
    public String getSummary(){
        return taxTypeId+"\n"+taxName+"\nCode:"+taxCode+"\nRate:"+rate+"%"+filingFrequency+"\nActive:"+active;
    }
    public String getTaxTypeId(){
        return taxTypeId;
    } 
    public void setTaxTypeId(String taxTypeId){
        this.taxTypeId=taxTypeId;
    }
    public String getTaxCode(){
        return taxCode;
    } 
    public void setTaxCode(String taxCode){
        this.taxCode=taxCode;
    }
    public String getTaxName(){
        return taxName;
    } public void setTaxName(String taxName){
        this.taxName=taxName;
    }
    public BigDecimal getRate(){
        return rate;
    } 
    public void setRate(BigDecimal rate){
        this.rate=rate;
    }
    public String getFilingFrequency(){
        return filingFrequency;
    } public void setFilingFrequency(String filingFrequency){
        this.filingFrequency=filingFrequency;
    }
    public boolean getActive(){
        return active;
    } public void setActive(boolean active){
        this.active=active;
    }
}
