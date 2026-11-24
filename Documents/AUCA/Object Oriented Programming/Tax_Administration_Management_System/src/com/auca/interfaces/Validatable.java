package com.auca.interfaces;
import com.auca.exceptions.InvalidTaxPeriodException;
import com.auca.exceptions.OverpaymentException;
import com.auca.exceptions.ValidationException;
public interface Validatable {
    void validate() throws ValidationException, InvalidTaxPeriodException, OverpaymentException;
    void printDetails();
    String getSummary();
}