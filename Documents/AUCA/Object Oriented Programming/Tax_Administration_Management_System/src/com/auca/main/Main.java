package com.auca.main;

import com.auca.individualTaxPayer.IndividualTaxPayer;
import com.auca.corporateTaxPayer.CorporateTaxPayer;
import com.auca.revenueOfficer.RevenueOfficer;
import com.auca.abstracts.*;
import com.auca.taxType.TaxType;
import com.auca.taxObligation.TaxObligation;
import com.auca.taxDeclaration.TaxDeclaration;
import com.auca.taxAssessment.TaxAssessment;
import com.auca.taxPayment.TaxPayment;
import com.auca.penalty.Penalty;
import com.auca.taxRefund.TaxRefund;
import com.auca.taxClearance.TaxClearance;
import com.auca.exceptions.*;
import com.auca.interfaces.Identifiable;

import java.util.Scanner;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.math.BigDecimal;
import java.math.RoundingMode;

public class Main {
    static Scanner sc = new Scanner(System.in);

    static IndividualTaxPayer[] individuals = new IndividualTaxPayer[100]; static int nInd = 0;
    static CorporateTaxPayer[] corporates = new CorporateTaxPayer[100]; static int nCorp = 0;
    static RevenueOfficer[] officers = new RevenueOfficer[100]; static int nOff = 0;
    static TaxType[] taxTypes = new TaxType[100]; static int nType = 0;
    static TaxObligation[] obligations = new TaxObligation[200]; static int nObl = 0;
    static TaxDeclaration[] declarations = new TaxDeclaration[300]; static int nDecl = 0;
    static TaxAssessment[] assessments = new TaxAssessment[300]; static int nAss = 0;
    static TaxPayment[] payments = new TaxPayment[300]; static int nPay = 0;
    static Penalty[] penalties = new Penalty[300]; static int nPen = 0;
    static TaxRefund[] refunds = new TaxRefund[100]; static int nRef = 0;
    static TaxClearance[] clearances = new TaxClearance[100]; static int nClr = 0;

    public static void main(String[] args) {
        seedDemoData();

        while (true) {
            System.out.println("\n================ TAX ADMINISTRATION MANAGEMENT ================");
            System.out.println(" 1 Register Individual Taxpayer  12 Record Tax Payment");
            System.out.println(" 2 Register Corporate Taxpayer   13 Calculate / Record Penalty");
            System.out.println(" 3 Register Revenue Officer      14 Request / Approve Refund");
            System.out.println(" 4 Register Tax Type             15 Request / Issue Tax Clearance");
            System.out.println(" 5 Create Tax Obligation         16 Search Record by ID / TIN");
            System.out.println(" 6 File Tax Declaration          17 Update Eligible Record");
            System.out.println(" 7 Assess Declaration            18 View Taxpayer Statement");
            System.out.println(" 8 Confirm Assessment            19 View Outstanding Balances");
            System.out.println(" 9 View All Records              20 View Tax Reports");
            System.out.println("10 View Declaration History      21 Demonstrate Polymorphism");
            System.out.println("11 View Assessment History        0 Exit");
            System.out.print("Select option: ");
            String choice = sc.nextLine().trim();
            try {
                switch (choice) {
                    case "1": registerIndividual(); break;
                    case "2": registerCorporate(); break;
                    case "3": registerOfficer(); break;
                    case "4": registerTaxType(); break;
                    case "5": createObligation(); break;
                    case "6": fileDeclaration(); break;
                    case "7": assessDeclaration(); break;
                    case "8": confirmAssessment(); break;
                    case "9": viewAll(); break;
                    case "10": viewDeclarationHistory(); break;
                    case "11": viewAssessmentHistory(); break;
                    case "12": recordPayment(); break;
                    case "13": recordPenalty(); break;
                    case "14": requestRefund(); break;
                    case "15": requestClearance(); break;
                    case "16": search(); break;
                    case "17": updateRecord(); break;
                    case "18": viewStatement(); break;
                    case "19": viewOutstanding(); break;
                    case "20": viewReports(); break;
                    case "21": demonstratePolymorphism(); break;
                    case "0": System.out.println("Goodbye."); return;
                    default: System.out.println("Unknown option. Try again.");
                }
            } catch (ValidationException | DuplicateRecordException | RecordNotFoundException | PrerequisiteMissingException | InvalidTaxPeriodException | InvalidTaxCalculationException | OverpaymentException | UnauthorizedApprovalException | InvalidStatusTransitionException e) {
                System.out.println("Error: " + e.getMessage() + " - re-enter only that field.");
            } catch (NumberFormatException e) {
                System.out.println("Error: Invalid number. Re-enter only that field.");
            } catch (DateTimeParseException e) {
                System.out.println("Error: Invalid date. Use YYYY-MM-DD.");
            } catch (NullPointerException e) {
                System.out.println("Error: Missing record. Register prerequisite first.");
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    static void seedDemoData() {
        try {
            individuals[nInd++] = new IndividualTaxPayer("P001","Mike","Wacu","mike@mail.com","+250788000001",LocalDate.parse("2000-01-01"),"123456789",LocalDate.parse("2024-01-10"),"ACTIVE","Kigali","Nyarugenge","Kigali Office","1192000012345678","Trader","Mike Shop",LocalDate.parse("2020-01-01"),new BigDecimal("5000000"),true);
            officers[nOff++] = new RevenueOfficer("O001","Ivan","K","ivan@rra.rw","+250788000002",LocalDate.parse("1985-05-05"),"STF001","Audit","Officer",LocalDate.parse("2015-01-01"),new BigDecimal("1<PASSWORD>"),true);
            taxTypes[nType++] = new TaxType("TT001","VAT","Value Added Tax",new BigDecimal("18"),"MONTHLY",true);
            taxTypes[nType++] = new TaxType("TT002","PAYE","Pay As You Earn",new BigDecimal("15"),"MONTHLY",true);
            taxTypes[nType++] = new TaxType("TT003","CIT","Corporate Income Tax",new BigDecimal("30"),"ANNUAL",true);
        } catch (Exception e) { System.out.println("Seed error: " + e.getMessage()); }
    }

    static String ask(String label) { System.out.print(label); return sc.nextLine().trim(); }
    static LocalDate askDate(String label) { System.out.print(label); return LocalDate.parse(sc.nextLine().trim()); }
    static BigDecimal askMoney(String label) { System.out.print(label); return new BigDecimal(sc.nextLine().trim()); }
    static boolean isCancel(String s) { return s.equalsIgnoreCase("CANCEL"); }

    static RegisteredTaxPayer findTaxpayerByTin(String tin) throws RecordNotFoundException {
        for (int i = 0; i < nInd; i++) if (individuals[i].getTin().equals(tin)) return individuals[i];
        for (int i = 0; i < nCorp; i++) if (corporates[i].getTin().equals(tin)) return corporates[i];
        throw new RecordNotFoundException("No taxpayer with TIN: " + tin);
    }
    static TaxType findTaxType(String code) throws RecordNotFoundException {
        for (int i = 0; i < nType; i++) if (taxTypes[i].getTaxCode().equalsIgnoreCase(code) || taxTypes[i].getTaxTypeId().equalsIgnoreCase(code)) return taxTypes[i];
        throw new RecordNotFoundException("No TaxType: " + code);
    }
    static TaxObligation findObligation(String id) throws RecordNotFoundException {
        for (int i = 0; i < nObl; i++) if (obligations[i].getObligationId().equalsIgnoreCase(id)) return obligations[i];
        throw new RecordNotFoundException("No obligation: " + id);
    }
    static TaxDeclaration findDeclaration(String id) throws RecordNotFoundException {
        for (int i = 0; i < nDecl; i++) if (declarations[i].getDeclarationId().equalsIgnoreCase(id)) return declarations[i];
        throw new RecordNotFoundException("No declaration: " + id);
    }
    static TaxAssessment findAssessment(String id) throws RecordNotFoundException {
        for (int i = 0; i < nAss; i++) if (assessments[i].getAssessmentId().equalsIgnoreCase(id)) return assessments[i];
        throw new RecordNotFoundException("No assessment: " + id);
    }
    static RevenueOfficer findOfficer(String staff) throws RecordNotFoundException {
        for (int i = 0; i < nOff; i++) if (officers[i].getStaffNumber().equalsIgnoreCase(staff)) return officers[i];
        throw new RecordNotFoundException("No officer: " + staff);
    }
    static boolean tinExists(String tin) {
        for (int i = 0; i < nInd; i++) if (individuals[i].getTin().equals(tin)) return true;
        for (int i = 0; i < nCorp; i++) if (corporates[i].getTin().equals(tin)) return true;
        return false;
    }
    static BigDecimal totalPaidForAssessment(String assessmentId) {
        BigDecimal sum = BigDecimal.ZERO;
        for (int i = 0; i < nPay; i++) if (payments[i].getAssessment().getAssessmentId().equalsIgnoreCase(assessmentId)) sum = sum.add(payments[i].getAmount());
        return sum;
    }
    static BigDecimal penaltiesForObligation(String obligationId) {
        BigDecimal sum = BigDecimal.ZERO;
        for (int i = 0; i < nPen; i++) if (penalties[i].getObligation().getObligationId().equalsIgnoreCase(obligationId)) sum = sum.add(penalties[i].getPenaltyAmount());
        return sum;
    }
    static BigDecimal outstandingForAssessment(TaxAssessment a) {
        BigDecimal pen = penaltiesForObligation(a.getDeclaration().getObligation().getObligationId());
        return a.getTotal().add(pen).subtract(totalPaidForAssessment(a.getAssessmentId()));
    }

    static void registerIndividual() throws Exception {
        System.out.println("---- REGISTER INDIVIDUAL TAXPAYER ----");
        System.out.println("Type CANCEL at any step to discard. BACK goes to prior step.");
        System.out.println("STEP 1 OF 4 - PERSONAL DETAILS");
        String pid = ask("01 Party ID [String, 4-30] : "); if (isCancel(pid)) { System.out.println("Cancelled. Nothing saved."); return; }
        String fn = ask("02 First name [2-60] : "); if (isCancel(fn)) return;
        String ln = ask("03 Last name [2-60] : "); if (isCancel(ln)) return;
        String em = ask("04 Email : "); String ph = ask("05 Phone [10-15 digits] : ");
        LocalDate dob = askDate("06 Date of birth [YYYY-MM-DD] : ");

        System.out.println("STEP 2 OF 4 - TAXPAYER DETAILS");
        String tin = ask("07 TIN [9 digits] : ");
        if (tinExists(tin)) throw new DuplicateRecordException("Duplicate TIN: " + tin);
        LocalDate reg = askDate("08 Registration date [YYYY-MM-DD] : ");
        String dis = ask("09 District : "); String sec = ask("10 Sector : "); String off = ask("11 Tax Office : ");

        System.out.println("STEP 3 OF 4 - INDIVIDUAL DETAILS");
        String nid = ask("12 National ID [16 digits] : ");
        for (int i = 0; i < nInd; i++) if (individuals[i].getNationalId().equals(nid)) throw new DuplicateRecordException("Duplicate National ID: " + nid);
        String occ = ask("13 Occupation : "); String biz = ask("14 Business name : ");
        LocalDate start = askDate("15 Business start [YYYY-MM-DD] : ");
        BigDecimal turn = askMoney("16 Annual turnover : ");
        boolean res = ask("17 Resident YES/NO : ").equalsIgnoreCase("YES");

        IndividualTaxPayer t = new IndividualTaxPayer(pid, fn, ln, em, ph, dob, tin, reg, "ACTIVE", dis, sec, off, nid, occ, biz, start, turn, res);
        System.out.println("STEP 4 OF 4 - REVIEW ALL 18 FIELDS"); t.printDetails();
        String c = ask("[1] SAVE [2] EDIT FIELD [0] CANCEL : ");
        if (c.equals("1")) {
            t.validate();
            if (nInd >= 100) { System.out.println("Capacity reached (100). Cannot save."); return; }
            individuals[nInd++] = t; System.out.println("Saved.");
        } else if (c.equals("2")) {
            System.out.println("Edit: re-run registration, valid fields are kept in this demo by re-typing only the wrong one.");
            registerIndividual();
        } else System.out.println("Cancelled. Nothing saved.");
    }

    static void registerCorporate() throws Exception {
        System.out.println("---- REGISTER CORPORATE TAXPAYER ----");
        System.out.println("STEP 1 OF 4");
        String pid = ask("01 Party ID [4-30] : "); if (isCancel(pid)) return;
        String fn = ask("02 Contact first name [2-60] : ");
        String ln = ask("03 Contact last name [2-60] : ");
        String em = ask("04 Email : "); String ph = ask("05 Phone : ");
        LocalDate dob = askDate("06 Contact DOB [YYYY-MM-DD] : ");
        System.out.println("STEP 2 OF 4");
        String tin = ask("07 TIN [9 digits] : ");
        if (tinExists(tin)) throw new DuplicateRecordException("Duplicate TIN: " + tin);
        LocalDate reg = askDate("08 Registration date : ");
        String dis = ask("09 District : "); String sec = ask("10 Sector : "); String off = ask("11 Tax Office : ");
        System.out.println("STEP 3 OF 4");
        String compNo = ask("12 Company Reg No [5-30 A-Z0-9-] : ");
        for (int i = 0; i < nCorp; i++) if (corporates[i].getCompanyRegistrationNo().equalsIgnoreCase(compNo)) throw new DuplicateRecordException("Duplicate Company No: " + compNo);
        String legal = ask("13 Legal name [3-120] : ");
        LocalDate incorp = askDate("14 Incorporation date : ");
        String sector = ask("15 Business sector : ");
        String rep = ask("16 Authorized representative : ");
        BigDecimal turn = askMoney("17 Annual turnover : ");
        CorporateTaxPayer t = new CorporateTaxPayer(pid, fn, ln, em, ph, dob, tin, reg, "ACTIVE", dis, sec, off, compNo, legal, incorp, sector, rep, turn);
        System.out.println("STEP 4 OF 4 - REVIEW"); t.printDetails();
        if (ask("[1] SAVE [0] CANCEL : ").equals("1")) {
            t.validate();
            if (nCorp >= 100) { System.out.println("Capacity reached."); return; }
            corporates[nCorp++] = t; System.out.println("Saved.");
        } else System.out.println("Cancelled. Nothing saved.");
    }

    static void registerOfficer() throws Exception {
        System.out.println("---- REGISTER REVENUE OFFICER ----");
        String pid = ask("01 Party ID : "); if (isCancel(pid)) return;
        String fn = ask("02 First name : "); String ln = ask("03 Last name : ");
        String em = ask("04 Email : "); String ph = ask("05 Phone : ");
        LocalDate dob = askDate("06 DOB : ");
        String staff = ask("07 Staff number : ");
        for (int i = 0; i < nOff; i++) if (officers[i].getStaffNumber().equalsIgnoreCase(staff)) throw new DuplicateRecordException("Duplicate staff number: " + staff);
        String dept = ask("08 Department : "); String role = ask("09 Role : ");
        LocalDate hire = askDate("10 Hire date : ");
        BigDecimal limit = askMoney("11 Approval limit : ");
        boolean active = ask("12 Active YES/NO : ").equalsIgnoreCase("YES");
        RevenueOfficer o = new RevenueOfficer(pid, fn, ln, em, ph, dob, staff, dept, role, hire, limit, active);
        o.validate();
        if (nOff >= 100) { System.out.println("Capacity reached."); return; }
        officers[nOff++] = o; System.out.println("Officer saved."); o.printDetails();
    }

    static void registerTaxType() throws Exception {
        System.out.println("---- REGISTER TAX TYPE ----");
        String id = ask("01 TaxType ID : "); if (isCancel(id)) return;
        String code = ask("02 Tax code (e.g. VAT) : ");
        for (int i = 0; i < nType; i++) if (taxTypes[i].getTaxCode().equalsIgnoreCase(code)) throw new DuplicateRecordException("Duplicate tax code: " + code);
        String name = ask("03 Tax name : ");
        BigDecimal rate = askMoney("04 Rate [0-100] : ");
        String freq = ask("05 Filing frequency MONTHLY/QUARTERLY/ANNUAL : ");
        boolean active = ask("06 Active YES/NO : ").equalsIgnoreCase("YES");
        TaxType t = new TaxType(id, code, name, rate, freq, active);
        t.validate();
        if (nType >= 100) { System.out.println("Capacity reached."); return; }
        taxTypes[nType++] = t; System.out.println("TaxType saved."); t.printDetails();
    }

    static void createObligation() throws Exception {
        System.out.println("---- CREATE TAX OBLIGATION ----");
        if (nInd + nCorp == 0) throw new PrerequisiteMissingException("No taxpayer. Register taxpayer first (Option 1/2).");
        if (nType == 0) throw new PrerequisiteMissingException("No TaxType. Register TaxType first (Option 4).");
        String id = ask("01 Obligation ID : "); if (isCancel(id)) return;
        for (int i = 0; i < nObl; i++) if (obligations[i].getObligationId().equalsIgnoreCase(id)) throw new DuplicateRecordException("Duplicate obligation ID: " + id);
        String tin = ask("02 Taxpayer TIN : ");
        RegisteredTaxPayer tp = findTaxpayerByTin(tin);
        String code = ask("03 TaxType code (VAT/PAYE/CIT) : ");
        TaxType tt = findTaxType(code);
        LocalDate ps = askDate("04 Period start [YYYY-MM-DD] : ");
        LocalDate pe = askDate("05 Period end [YYYY-MM-DD] : ");
        LocalDate due = askDate("06 Due date [YYYY-MM-DD] : ");
        for (int i = 0; i < nObl; i++) {
            TaxObligation o = obligations[i];
            if (o.getTaxpayer().getTin().equals(tin) && o.getTaxType().getTaxCode().equalsIgnoreCase(code)) {
                if (!(pe.isBefore(o.getPeriodStart()) || ps.isAfter(o.getPeriodEnd())))
                    throw new DuplicateRecordException("Overlapping obligation for same taxpayer + tax type exists: " + o.getObligationId());
            }
        }
        TaxObligation o = new TaxObligation(id, tp, tt, ps, pe, due);
        o.validate(); // throws InvalidTaxPeriodException if period wrong
        if (nObl >= 200) { System.out.println("Capacity reached."); return; }
        obligations[nObl++] = o; System.out.println("Obligation saved."); o.printDetails();
    }


    static void fileDeclaration() throws Exception {
        System.out.println("---- FILE TAX DECLARATION ----");
        if (nObl == 0) throw new PrerequisiteMissingException("No obligation. Create obligation first (Option 5).");
        String id = ask("01 Declaration ID : "); if (isCancel(id)) return;
        for (int i = 0; i < nDecl; i++) if (declarations[i].getDeclarationId().equalsIgnoreCase(id)) throw new DuplicateRecordException("Duplicate declaration ID: " + id);
        String oblId = ask("02 Obligation ID : ");
        TaxObligation obl = findObligation(oblId);
        for (int i = 0; i < nDecl; i++) if (declarations[i].getObligation().getObligationId().equalsIgnoreCase(oblId) && declarations[i].isActive())
            throw new DuplicateRecordException("Second active declaration for same obligation not allowed: " + declarations[i].getDeclarationId());
        LocalDate filing = askDate("03 Filing date [YYYY-MM-DD] : ");
        BigDecimal taxable = askMoney("04 Taxable amount : ");
        BigDecimal declared = askMoney("05 Declared tax : ");
        String status = filing.isAfter(obl.getDueDate()) ? "LATE" : "FILED";
        TaxDeclaration d = new TaxDeclaration(id, obl, filing, taxable, declared, status);
        d.validate(); 
        if (nDecl >= 300) { System.out.println("Capacity reached."); return; }
        declarations[nDecl++] = d; System.out.println("Declaration saved. Status: " + status + " | Expected: " + d.expectedTax()); d.printDetails();
    }

    static void assessDeclaration() throws Exception {
        System.out.println("---- ASSESS DECLARATION ----");
        String declId = ask("01 Declaration ID : ");
        TaxDeclaration d = findDeclaration(declId);
        if ("REJECTED".equalsIgnoreCase(d.getStatus())) throw new ValidationException("Rejected declaration cannot be assessed");
        String assId = ask("02 Assessment ID : ");
        for (int i = 0; i < nAss; i++) if (assessments[i].getAssessmentId().equalsIgnoreCase(assId)) throw new DuplicateRecordException("Duplicate assessment ID: " + assId);
        BigDecimal assessed = askMoney("03 Assessed tax : ");
        BigDecimal adj = askMoney("04 Adjustment amount (0 if none) : ");
        LocalDate date = askDate("05 Assessment date : ");
        TaxAssessment a = new TaxAssessment(assId, d, assessed, adj, date, "DRAFT");
        a.validate();
        if (nAss >= 300) { System.out.println("Capacity reached."); return; }
        assessments[nAss++] = a; d.setStatus("ASSESSED");
        System.out.println("Assessment saved (DRAFT). Total: " + a.getTotal()); a.printDetails();
    }


    static void confirmAssessment() throws Exception {
        String id = ask("Assessment ID to CONFIRM : ");
        TaxAssessment a = findAssessment(id);
        a.changeStatus("CONFIRMED"); // throws InvalidStatusTransitionException if CANCELLED / already CONFIRMED->DRAFT
        System.out.println("Assessment CONFIRMED. Total: " + a.getTotal()); a.printDetails();
    }

    static void recordPayment() throws Exception {
        System.out.println("---- RECORD TAX PAYMENT ----");
        String assId = ask("01 Assessment ID : ");
        TaxAssessment a = findAssessment(assId);
        if (!"CONFIRMED".equalsIgnoreCase(a.getStatus())) throw new InvalidStatusTransitionException("Payments require CONFIRMED assessment. Current: " + a.getStatus());
        String payId = ask("02 Payment ID : "); if (isCancel(payId)) return;
        String ref = ask("03 Payment reference : ");
        for (int i = 0; i < nPay; i++) if (payments[i].getPaymentReference().equalsIgnoreCase(ref)) throw new DuplicateRecordException("Duplicate payment reference: " + ref);
        BigDecimal amt = askMoney("04 Amount : ");
        BigDecimal outstanding = outstandingForAssessment(a);
        System.out.println("Outstanding for this assessment (incl. penalties): " + outstanding);
        if (amt.compareTo(outstanding) > 0) throw new OverpaymentException("Payment " + amt + " exceeds outstanding " + outstanding);
        LocalDate date = askDate("05 Payment date : ");
        String method = ask("06 Method CASH/BANK/MOMO/CARD : ");
        TaxPayment p = new TaxPayment(payId, a, ref, amt, date, method);
        p.validate();
        if (nPay >= 300) { System.out.println("Capacity reached."); return; }
        payments[nPay++] = p; System.out.println("Payment saved. Remaining outstanding: " + outstanding.subtract(amt)); p.printDetails();
    }

    static void recordPenalty() throws Exception {
        System.out.println("---- CALCULATE / RECORD PENALTY ----");
        String oblId = ask("01 Obligation ID : ");
        TaxObligation obl = findObligation(oblId);
        String type = ask("02 Penalty type LATE_FILING/LATE_PAYMENT : ");
        for (int i = 0; i < nPen; i++) if (penalties[i].getObligation().getObligationId().equalsIgnoreCase(oblId) && penalties[i].getPenaltyType().equalsIgnoreCase(type))
            throw new DuplicateRecordException("Penalty already exists for this obligation + type");
        BigDecimal base = askMoney("03 Base amount : ");
        BigDecimal rate = new BigDecimal("5"); // illustrative 5%, not legal rate
        BigDecimal amount = base.multiply(rate).divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
        System.out.println("Calculated penalty (5%): " + amount);
        String pid = ask("04 Penalty ID : ");
        Penalty p = new Penalty(pid, obl, type, base, rate, amount);
        p.validate();
        if (nPen >= 300) { System.out.println("Capacity reached."); return; }
        penalties[nPen++] = p; System.out.println("Penalty saved."); p.printDetails();
    }

    static void requestRefund() throws Exception {
        System.out.println("---- REQUEST / APPROVE REFUND ----");
        String assId = ask("01 Assessment ID : ");
        TaxAssessment a = findAssessment(assId);
       
        BigDecimal paid = totalPaidForAssessment(assId);
        BigDecimal due = a.getTotal().add(penaltiesForObligation(a.getDeclaration().getObligation().getObligationId()));
        BigDecimal overpayment = paid.subtract(due);
        System.out.println("Paid: " + paid + " | Due: " + due + " | Overpayment: " + overpayment);
        if (overpayment.compareTo(BigDecimal.ZERO) <= 0) throw new OverpaymentException("No verified overpayment. Cannot request refund.");
        String refId = ask("02 Refund ID : ");
        for (int i = 0; i < nRef; i++) if (refunds[i].getRefundId().equalsIgnoreCase(refId)) throw new DuplicateRecordException("Duplicate refund ID: " + refId);
        for (int i = 0; i < nRef; i++) if (refunds[i].getAssessment().getAssessmentId().equalsIgnoreCase(assId) && "REQUESTED".equalsIgnoreCase(refunds[i].getStatus()))
            throw new DuplicateRecordException("Duplicate pending refund for same assessment exists");
        BigDecimal amt = askMoney("03 Requested amount (<= overpayment) : ");
        LocalDate date = askDate("04 Request date : ");
        TaxRefund r = new TaxRefund(refId, a.getDeclaration().getObligation().getTaxpayer(), a, amt, date, "REQUESTED");
        r.validate();
        String approve = ask("Approve now? YES/NO : ");
        if (approve.equalsIgnoreCase("YES")) {
            String staff = ask("Officer staff number : ");
            RevenueOfficer off = findOfficer(staff);
            r.approve(off, overpayment); 
            System.out.println("Refund APPROVED by " + off.getDisplayName());
        }
        if (nRef >= 100) { System.out.println("Capacity reached."); return; }
        refunds[nRef++] = r; System.out.println("Refund saved."); r.printDetails();
    }

    
    static void requestClearance() throws Exception {
        System.out.println("---- REQUEST / ISSUE TAX CLEARANCE ----");
        String tin = ask("01 Taxpayer TIN : ");
        RegisteredTaxPayer tp = findTaxpayerByTin(tin);
        String clrId = ask("02 Clearance ID : ");
        for (int i = 0; i < nClr; i++) if (clearances[i].getClearanceId().equalsIgnoreCase(clrId)) throw new DuplicateRecordException("Duplicate clearance ID: " + clrId);
        LocalDate req = askDate("03 Request date : ");
        LocalDate exp = askDate("04 Expiry date (must be after request) : ");
        TaxClearance c = new TaxClearance(clrId, tp, req, exp, "REQUESTED", null);
        c.validate();
        String approve = ask("Approve now? YES/NO : ");
        if (approve.equalsIgnoreCase("YES")) {
            boolean hasOverdue = false, hasUnresolved = false;
            for (int i = 0; i < nAss; i++) {
                TaxAssessment a = assessments[i];
                if (a.getDeclaration().getObligation().getTaxpayer().getTin().equals(tin)) {
                    if (outstandingForAssessment(a).compareTo(BigDecimal.ZERO) > 0 && a.getDeclaration().getObligation().getDueDate().isBefore(LocalDate.now())) hasOverdue = true;
                }
            }
            for (int i = 0; i < nDecl; i++) if (declarations[i].getObligation().getTaxpayer().getTin().equals(tin) && !"ASSESSED".equalsIgnoreCase(declarations[i].getStatus()) && !"REJECTED".equalsIgnoreCase(declarations[i].getStatus())) hasUnresolved = true;
            String staff = ask("Approving officer staff number : ");
            RevenueOfficer off = findOfficer(staff);
            c.approve(off, hasOverdue, hasUnresolved); 
            System.out.println("Clearance APPROVED by " + off.getDisplayName());
        }
        if (nClr >= 100) { System.out.println("Capacity reached."); return; }
        clearances[nClr++] = c; System.out.println("Clearance saved."); c.printDetails();
    }

    
    static void viewAll() {
        System.out.println("===== ALL RECORDS =====");
        System.out.println(" Individuals (" + nInd + ") "); 
        for (int i = 0; i < nInd; i++) individuals[i].printDetails();
        System.out.println(" Corporates (" + nCorp + ")"); 
        for (int i = 0; i < nCorp; i++) corporates[i].printDetails();
        System.out.println(" Officers (" + nOff + ")"); 
        for (int i = 0; i < nOff; i++) officers[i].printDetails();
        System.out.println(" TaxTypes (" + nType + ")"); 
        for (int i = 0; i < nType; i++) taxTypes[i].printDetails();
        System.out.println(" Obligations (" + nObl + ") "); 
        for (int i = 0; i < nObl; i++) obligations[i].printDetails();
        System.out.println(" Declarations (" + nDecl + ") "); 
        for (int i = 0; i < nDecl; i++) declarations[i].printDetails();
        System.out.println(" Assessments (" + nAss + ") "); 
        for (int i = 0; i < nAss; i++) assessments[i].printDetails();
        System.out.println(" Payments (" + nPay + ") "); 
        for (int i = 0; i < nPay; i++) payments[i].printDetails();
        System.out.println(" Penalties (" + nPen + ") "); 
        for (int i = 0; i < nPen; i++) penalties[i].printDetails();
        System.out.println(" Refunds (" + nRef + ") "); 
        for (int i = 0; i < nRef; i++) refunds[i].printDetails();
        System.out.println(" Clearances (" + nClr + ") "); 
        for (int i = 0; i < nClr; i++) clearances[i].printDetails();
    }
    static void viewDeclarationHistory() {
        System.out.println(" Declaration History ");
        for (int i = 0; i < nDecl; i++) declarations[i].printDetails();
    }
    static void viewAssessmentHistory() {
        System.out.println(" Assessment History ");
        for (int i = 0; i < nAss; i++) assessments[i].printDetails();
    }

  
    static void search() throws RecordNotFoundException {
        String q = ask("Enter TIN / ID to search: ");
        for (int i = 0; i < nInd; i++) if (individuals[i].getTin().equals(q) || individuals[i].getId().equals(q)) { 
            individuals[i].printDetails(); 
            return; 
        }
        for (int i = 0; i < nCorp; i++) if (corporates[i].getTin().equals(q) || corporates[i].getId().equals(q)) { 
            corporates[i].printDetails(); 
            return; 
        }
        for (int i = 0; i < nOff; i++) if (officers[i].getStaffNumber().equals(q)) { 
            officers[i].printDetails(); 
            return; 
        }
        for (int i = 0; i < nType; i++) if (taxTypes[i].getTaxCode().equalsIgnoreCase(q) || taxTypes[i].getId().equalsIgnoreCase(q)) { 
            taxTypes[i].printDetails(); 
            return; 
        }
        for (int i = 0; i < nObl; i++) if (obligations[i].getId().equalsIgnoreCase(q)) { 
            obligations[i].printDetails(); 
            return; 
        }
        for (int i = 0; i < nDecl; i++) if (declarations[i].getId().equalsIgnoreCase(q)) { 
            declarations[i].printDetails(); 
            return; 
        }
        for (int i = 0; i < nAss; i++) if (assessments[i].getId().equalsIgnoreCase(q)) { 
            assessments[i].printDetails(); 
            return; 
        }
        for (int i = 0; i < nPay; i++) if (payments[i].getPaymentReference().equalsIgnoreCase(q) || payments[i].getId().equalsIgnoreCase(q)) { 
            payments[i].printDetails(); return; 
        }
        for (int i = 0; i < nRef; i++) if (refunds[i].getId().equalsIgnoreCase(q)) { 
            refunds[i].printDetails(); 
            return; 
        }
        for (int i = 0; i < nClr; i++) if (clearances[i].getId().equalsIgnoreCase(q)) { 
            clearances[i].printDetails(); 
            return; 
        }
        throw new RecordNotFoundException("No record found for: " + q);
    }

    static void updateRecord() throws Exception {
        System.out.println("--- UPDATE ELIGIBLE RECORD ---");
        System.out.println("1 Update Individual first name | 2 Update TaxType rate | 3 Cancel Assessment (DRAFT only)");
        String c = ask("Choose: ");
        if (c.equals("1")) {
            String tin = ask("TIN: "); RegisteredTaxPayer tp = findTaxpayerByTin(tin);
            String newName = ask("New first name: ");
            if (tp instanceof TaxParty) ((TaxParty) tp).setFirstName(newName);
            tp.validate(); System.out.println("Updated."); tp.printDetails();
        } else if (c.equals("2")) {
            String code = ask("Tax code: "); TaxType t = findTaxType(code);
            t.setRate(askMoney("New rate 0-100: ")); t.validate(); System.out.println("Updated."); t.printDetails();
        } else if (c.equals("3")) {
            String id = ask("Assessment ID: "); TaxAssessment a = findAssessment(id);
            if (!"DRAFT".equalsIgnoreCase(a.getStatus())) throw new InvalidStatusTransitionException("Only DRAFT assessment can be cancelled. Current: " + a.getStatus());
            a.changeStatus("CANCELLED"); System.out.println("Assessment cancelled.");
        } else System.out.println("Unknown update option.");
    }

    static void viewStatement() throws Exception {
        String tin = ask("Taxpayer TIN for statement: ");
        RegisteredTaxPayer tp = findTaxpayerByTin(tin);
        System.out.println("===== TAXPAYER STATEMENT ====="); tp.printDetails();
        BigDecimal totalDue = BigDecimal.ZERO, totalPaid = BigDecimal.ZERO;
        for (int i = 0; i < nObl; i++) if (obligations[i].getTaxpayer().getTin().equals(tin)) obligations[i].printDetails();
        for (int i = 0; i < nDecl; i++) if (declarations[i].getObligation().getTaxpayer().getTin().equals(tin)) declarations[i].printDetails();
        for (int i = 0; i < nAss; i++) if (assessments[i].getDeclaration().getObligation().getTaxpayer().getTin().equals(tin)) {
            assessments[i].printDetails();
            totalDue = totalDue.add(assessments[i].getTotal());
            totalPaid = totalPaid.add(totalPaidForAssessment(assessments[i].getAssessmentId()));
        }
        System.out.println("Total Assessed: " + totalDue + " | Total Paid: " + totalPaid + " | Outstanding: " + totalDue.subtract(totalPaid));
    }

    static void viewOutstanding() {
        System.out.println("===== OUTSTANDING BALANCES =====");
        for (int i = 0; i < nAss; i++) {
            BigDecimal out = outstandingForAssessment(assessments[i]);
            if (out.compareTo(BigDecimal.ZERO) > 0) {
                System.out.println(assessments[i].getAssessmentId() + " | Taxpayer: " + assessments[i].getDeclaration().getObligation().getTaxpayer().getDisplayName() + " (" + assessments[i].getDeclaration().getObligation().getTaxpayer().getTin() + ") | Outstanding: " + out + " | Status: " + assessments[i].getStatus());
            }
        }
    }

    static void viewReports() {
        System.out.println("===== TAX REPORTS =====");
        BigDecimal totalTax = BigDecimal.ZERO, totalPay = BigDecimal.ZERO, totalPen = BigDecimal.ZERO, totalRef = BigDecimal.ZERO;
        for (int i = 0; i < nAss; i++) totalTax = totalTax.add(assessments[i].getTotal());
        for (int i = 0; i < nPay; i++) totalPay = totalPay.add(payments[i].getAmount());
        for (int i = 0; i < nPen; i++) totalPen = totalPen.add(penalties[i].getPenaltyAmount());
        for (int i = 0; i < nRef; i++) if ("APPROVED".equalsIgnoreCase(refunds[i].getStatus())) totalRef = totalRef.add(refunds[i].getRequestedAmount());
        System.out.println("Taxpayers: Individuals=" + nInd + ", Corporates=" + nCorp);
        System.out.println("Total Assessed: " + totalTax);
        System.out.println("Total Payments: " + totalPay);
        System.out.println("Total Penalties: " + totalPen);
        System.out.println("Total Approved Refunds: " + totalRef);
        System.out.println("Declarations: " + nDecl + "\nAssessments: " + nAss + "\nClearances: " + nClr);
    }

    
    static void demonstratePolymorphism() {
        System.out.println(" Polymorphism via TaxParty[] ");
        TaxParty[] parties = new TaxParty[300]; int n = 0;
        for (int i = 0; i < nInd; i++) parties[n++] = individuals[i];
        for (int i = 0; i < nCorp; i++) parties[n++] = corporates[i];
        for (int i = 0; i < nOff; i++) parties[n++] = officers[i];
        for (int i = 0; i < n; i++) {
            System.out.println(parties[i].getSummary()); 
            parties[i].printDetails();
            System.out.println("-------");
        }
        System.out.println(" Polymorphism via Identifiable[] ");
        Identifiable[] all = new Identifiable[1000]; int m = 0;
        for (int i = 0; i < n; i++) all[m++] = parties[i];
        for (int i = 0; i < nType; i++) all[m++] = taxTypes[i];
        for (int i = 0; i < nObl; i++) all[m++] = obligations[i];
        for (int i = 0; i < nDecl; i++) all[m++] = declarations[i];
        for (int i = 0; i < nAss; i++) all[m++] = assessments[i];
        for (int i = 0; i < nPay; i++) all[m++] = payments[i];
        for (int i = 0; i < nPen; i++) all[m++] = penalties[i];
        for (int i = 0; i < nRef; i++) all[m++] = refunds[i];
        for (int i = 0; i < nClr; i++) all[m++] = clearances[i];
        for (int i = 0; i < m; i++) System.out.println(all[i].getId() + "\n" + all[i].getDisplayName() + "\nActive: " + all[i].isActive());
    }
}