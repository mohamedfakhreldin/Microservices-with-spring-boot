package com.microservices.loans.services.impl;

import java.util.Optional;
import java.util.Random;

import org.springframework.stereotype.Service;

import com.microservices.loans.dto.LoansDto;
import com.microservices.loans.entity.loan.Loan;
import com.microservices.loans.exception.LoanAlreadyExistsException;
import com.microservices.loans.exception.ResourceNotFoundException;
import com.microservices.loans.mapper.LoanMapper;
import com.microservices.loans.repository.LoanRepository;
import com.microservices.loans.services.LoanService;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class LoanServiceImpl implements LoanService {

    private final LoanRepository loanRepository;

    @Override
    public void createLoan(LoansDto loansDto) {
        Optional<Loan> optionalLoan = loanRepository.findByMobileNumber(loansDto.getMobileNumber());
        if (optionalLoan.isPresent()) {
            throw new LoanAlreadyExistsException(
                "Loan already registered with given mobileNumber " + loansDto.getMobileNumber());
        }
        loanRepository.save(LoanMapper.mapToLoan(loansDto, new Loan()));
    }

    // private Loan createNewLoan(LoansDto loansDto) {
    //     Loan newLoan = new Loan();
    //     long randomLoanNumber = 1000000000L + new Random().nextInt(900000000);
    //     newLoan.setLoanNumber(String.valueOf(randomLoanNumber));
    //     newLoan.setLoanType(loansDto.getLoanType());
    //     newLoan.setMobileNumber(loansDto.getMobileNumber());
    //     newLoan.setTotalLoan(loansDto.getTotalLoan());
    //     newLoan.setAmountPaid(loansDto.getAmountPaid());
    //     newLoan.setOutstandingAmount(loansDto.getOutstandingAmount());
    //     return newLoan;
    // }

    @Override
    public LoansDto fetchLoan(String mobileNumber) {
        Loan loan = loanRepository.findByMobileNumber(mobileNumber)
            .orElseThrow(() -> new ResourceNotFoundException("Loan", "mobileNumber", mobileNumber));
        return LoanMapper.mapToLoansDto(loan, new LoansDto());
    }

    @Override
    public boolean updateLoan(LoansDto loansDto) {
        if (loansDto == null || loansDto.getLoanNumber() == null) {
            // Fallback: update by mobile number
            Loan loan = loanRepository.findByMobileNumber(loansDto.getMobileNumber())
                .orElseThrow(() -> new ResourceNotFoundException("Loan", "mobileNumber", loansDto.getMobileNumber()));
            LoanMapper.mapToLoan(loansDto, loan);
            loanRepository.save(loan);
            return true;
        }
        Loan loan = loanRepository.findByLoanNumber(loansDto.getLoanNumber())
            .orElseThrow(() -> new ResourceNotFoundException("Loan", "loanNumber", loansDto.getLoanNumber()));
        LoanMapper.mapToLoan(loansDto, loan);
        loanRepository.save(loan);
        return true;
    }

    @Override
    public boolean deleteLoan(String mobileNumber) {
        Loan loan = loanRepository.findByMobileNumber(mobileNumber)
            .orElseThrow(() -> new ResourceNotFoundException("Loan", "mobileNumber", mobileNumber));
        loanRepository.delete(loan);
        return true;
    }
}
