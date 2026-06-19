package com.microservices.loans.services;


import com.microservices.loans.dto.LoansDto;


public interface LoanService {
    
    public void createLoan(LoansDto loansDto);
    public LoansDto fetchLoan(String mobileNumber);
    public boolean updateLoan(LoansDto loansDto);
    public boolean deleteLoan(String mobileNumber);
}
