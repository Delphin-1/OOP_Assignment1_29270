package com.auca.corporateTaxPayer;
import com.auca.abstracts.RegisteredTaxPayer;
import com.auca.exceptions.ValidationException;
import java.time.LocalDate; 
import java.math.BigDecimal;
public class CorporateTaxPayer extends RegisteredTaxPayer {
    private String companyRegistrationNo; 
    private String legalName; 
    private LocalDate incorporationDate;
    private String businessSector; 
    private String authorizedRepresentative; 
    private BigDecimal annualTurnover;
    public CorporateTaxPayer(String partyId,String fn,String ln,String em,String ph,LocalDate dob,
        String tin,LocalDate reg,String st,String dis,String sec,String off,
        String compNo,String legal,LocalDate incorp,String sector,String rep,BigDecimal turn) {
        super(partyId,fn,ln,em,ph,dob,tin,reg,st,dis,sec,off);
        this.companyRegistrationNo=compNo; 
        this.legalName=legal; 
        this.incorporationDate=incorp;
        this.businessSector=sector; 
        this.authorizedRepresentative=rep; 
        this.annualTurnover=turn;
    }
    public String getCompanyRegistrationNo(){
        return companyRegistrationNo;
    } 
    public String getLegalName(){
        return legalName;
    }
    public void validate() throws ValidationException {
        super.validate();
        if(companyRegistrationNo==null || !companyRegistrationNo.matches("[A-Z0-9\\-]{5,30}")) throw new ValidationException("Company No must be 5-30 uppercase letters/digits/hyphens");
        if(legalName==null || legalName.trim().length()<3 || legalName.trim().length()>120) throw new ValidationException("Legal name must be 3-120 chars");
        if(annualTurnover==null || annualTurnover.compareTo(BigDecimal.ZERO)<0) throw new ValidationException("Turnover cannot be negative");
    }
    public void printDetails(){ 
        super.printDetails(); System.out.println("Company: "+companyRegistrationNo+" | Legal: "+legalName+" | Incorp: "+incorporationDate+" | Sector: "+businessSector+" | Rep: "+authorizedRepresentative+" | Turnover: "+annualTurnover); }
    public String getSummary(){ 
        return getTin()+" - "+legalName+" (Corporate)"; 
    }
    @Override
    public String getId() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getId'");
    }
}
