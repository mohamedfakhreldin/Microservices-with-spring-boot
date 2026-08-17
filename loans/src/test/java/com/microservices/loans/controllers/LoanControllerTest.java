package com.microservices.loans.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.microservices.loans.constants.LoansConstants;
import com.microservices.loans.dto.LoansContactInfoDto;
import com.microservices.loans.dto.LoansDto;
import com.microservices.loans.dto.ResponseDto;
import com.microservices.loans.services.LoanService;

@ExtendWith(MockitoExtension.class)
class LoanControllerTest {

    @Mock
    private LoanService loanService;

    @Mock
    private LoansContactInfoDto loansContactInfoDto;

    private LoanController loanController;

    @BeforeEach
    void setUp() {
        loanController = new LoanController(loanService, loansContactInfoDto, null);
    }

    @Test
    void createLoan_shouldReturn201() {
        LoansDto dto = new LoansDto();
        dto.setMobileNumber("1234567890");
        dto.setLoanNumber("L-1001");

        doNothing().when(loanService).createLoan(any(LoansDto.class));

        ResponseEntity<ResponseDto> response = loanController.createLoan(dto);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(LoansConstants.STATUS_201, response.getBody().getStatusCode());
    }

    @Test
    void fetchLoan_shouldReturnLoanDto() {
        LoansDto expected = new LoansDto();
        expected.setLoanNumber("L-2002");
        expected.setMobileNumber("1234567890");
        expected.setLoanType("Home");

        when(loanService.fetchLoan("1234567890")).thenReturn(expected);

        ResponseEntity<LoansDto> response = loanController.fetchLoanDetails("1234567890");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("L-2002", response.getBody().getLoanNumber());
    }

    @Test
    void getContactInfo_shouldReturnContactInfo() {
        ResponseEntity<LoansContactInfoDto> response = loanController.getContactInfo();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
    }
}
