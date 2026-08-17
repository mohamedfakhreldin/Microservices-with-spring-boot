package com.microservices.loans.services.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.microservices.loans.dto.LoansDto;
import com.microservices.loans.entity.loan.Loan;
import com.microservices.loans.exception.LoanAlreadyExistsException;
import com.microservices.loans.repository.LoanRepository;

@ExtendWith(MockitoExtension.class)
class LoanServiceImplTest {

    @Mock
    private LoanRepository loanRepository;

    @InjectMocks
    private LoanServiceImpl loanService;

    @Test
    void createLoan_shouldSaveLoan_whenLoanDoesNotExist() {
        LoansDto loansDto = new LoansDto();
        loansDto.setMobileNumber("1234567890");
        loansDto.setLoanNumber("L-1001");
        loansDto.setLoanType("Home");
        loansDto.setTotalLoan("500000");
        loansDto.setAmountPaid("200000");
        loansDto.setOutstandingAmount("300000");

        when(loanRepository.findByMobileNumber("1234567890")).thenReturn(Optional.empty());

        loanService.createLoan(loansDto);

        ArgumentCaptor<Loan> loanCaptor = ArgumentCaptor.forClass(Loan.class);
        verify(loanRepository).save(loanCaptor.capture());

        Loan savedLoan = loanCaptor.getValue();
        assertEquals("1234567890", savedLoan.getMobileNumber());
        assertEquals("L-1001", savedLoan.getLoanNumber());
        assertEquals("Home", savedLoan.getLoanType());
        assertEquals("500000", savedLoan.getTotalLoan());
    }

    @Test
    void createLoan_shouldThrowException_whenLoanAlreadyExists() {
        LoansDto loansDto = new LoansDto();
        loansDto.setMobileNumber("1234567890");
        loansDto.setLoanNumber("L-1001");

        when(loanRepository.findByMobileNumber("1234567890")).thenReturn(Optional.of(new Loan()));

        assertThrows(LoanAlreadyExistsException.class, () -> loanService.createLoan(loansDto));
    }

    @Test
    void fetchLoan_shouldReturnLoanDetails() {
        Loan loan = new Loan();
        loan.setMobileNumber("2345678901");
        loan.setLoanNumber("L-2002");
        loan.setLoanType("Car");
        loan.setTotalLoan("250000");
        loan.setAmountPaid("100000");
        loan.setOutstandingAmount("150000");

        when(loanRepository.findByMobileNumber("2345678901")).thenReturn(Optional.of(loan));

        LoansDto result = loanService.fetchLoan("2345678901");

        assertEquals("L-2002", result.getLoanNumber());
        assertEquals("Car", result.getLoanType());
        assertEquals("250000", result.getTotalLoan());
        assertEquals("150000", result.getOutstandingAmount());
    }

    @Test
    void updateLoan_shouldUpdateExistingLoanByLoanNumber() {
        LoansDto loansDto = new LoansDto();
        loansDto.setLoanNumber("L-3003");
        loansDto.setMobileNumber("3456789012");
        loansDto.setLoanType("Education");
        loansDto.setTotalLoan("600000");
        loansDto.setAmountPaid("150000");
        loansDto.setOutstandingAmount("450000");

        Loan existingLoan = new Loan();
        existingLoan.setLoanNumber("L-3003");
        existingLoan.setMobileNumber("old-number");

        when(loanRepository.findByLoanNumber("L-3003")).thenReturn(Optional.of(existingLoan));

        boolean updated = loanService.updateLoan(loansDto);

        assertEquals(true, updated);
        verify(loanRepository).save(existingLoan);
        assertEquals("3456789012", existingLoan.getMobileNumber());
        assertEquals("Education", existingLoan.getLoanType());
    }
}
