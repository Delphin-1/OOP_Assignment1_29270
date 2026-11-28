package com.auca.revenueOfficer;
import com.auca.abstracts.TaxParty;
import com.auca.exceptions.ValidationException;
import java.time.LocalDate; import java.math.BigDecimal;
public class RevenueOfficer extends TaxParty {
    private String staffNumber; 
    private String department; 
    private String role;
    private LocalDate hireDate; 
    private BigDecimal approvalLimit; 
    private boolean active;
    public RevenueOfficer(String partyId,String fn,String ln,String em,String ph,LocalDate dob,
        String staff,String dept,String role,LocalDate hire,BigDecimal limit,boolean active){
        super(partyId,fn,ln,em,ph,dob); 
        this.staffNumber=staff; 
        this.department=dept; 
        this.role=role;
        this.hireDate=hire; 
        this.approvalLimit=limit; 
        this.active=active;
    }
    public String getStaffNumber(){
        return staffNumber;
    } 
    public BigDecimal getApprovalLimit(){
        return approvalLimit;
    }
    public boolean isActive(){
        return active;
    } 
    public String getId(){
        return staffNumber;
    }
    public void validate() throws ValidationException {
        super.validate();
        if(staffNumber==null || staffNumber.trim().isEmpty()) throw new ValidationException("Staff number required");
        if(approvalLimit==null || approvalLimit.compareTo(BigDecimal.ZERO)<0) throw new ValidationException("Approval limit cannot be negative");
    }
    public void printDetails(){ 
        super.printDetails(); System.out.println("Staff: "+staffNumber+" | Dept: "+department+" | Role: "+role+" | Hire: "+hireDate+" | Limit: "+approvalLimit+" | Active: "+active); }
    public String getSummary(){ 
        return staffNumber+" - "+getDisplayName()+" - "+role; 
    }
}
