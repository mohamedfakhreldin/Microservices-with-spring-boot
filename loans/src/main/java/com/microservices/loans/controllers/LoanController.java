package com.microservices.loans.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.microservices.loans.constants.LoansConstants;
import com.microservices.loans.dto.LoansContactInfoDto;
import com.microservices.loans.dto.LoansDto;
import com.microservices.loans.dto.ResponseDto;
import com.microservices.loans.services.LoanService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import jakarta.validation.Valid;
import com.microservices.loans.validation.ValidMobile;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping(path = "/api/loans", produces = "application/json")
@Validated
@RequiredArgsConstructor
@Slf4j
@Tag(
    name = "Loans CRUD API",
    description = "Loans microservice CRUD REST API"
)
public class LoanController {
    private final LoanService loanService;
    @Autowired
    private final LoansContactInfoDto loansContactInfoDto;
    private static final Logger logger = LoggerFactory.getLogger(LoanController.class);

    @PostMapping
    @Operation(
        summary = "Create Loan API",
        description = "Create Loan API"
    )
    @ApiResponse(responseCode = "201", description = "Loan created successfully")
    @ApiResponse(responseCode = "400", description = "Invalid request")

    public ResponseEntity<ResponseDto> createLoan(@Valid @RequestBody LoansDto loansDto) {
        loanService.createLoan(loansDto);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(new ResponseDto(LoansConstants.STATUS_201, LoansConstants.MESSAGE_201));
    }
      @GetMapping("/fetch")
      @Operation(
        summary = "Fetch Loan API",
        description = "Fetch Loan API"
    )
    @ApiResponse(responseCode = "200", description = "Loan fetched successfully")
    @ApiResponse(responseCode = "400", description = "Invalid request")
    public ResponseEntity<LoansDto> fetchLoanDetails(@RequestParam
                                                               @ValidMobile
                                                               String mobileNumber) {
        logger.debug("fetchLoanDetails method started");
        LoansDto loansDto = loanService.fetchLoan(mobileNumber);
        logger.debug("fetchLoanDetails method ended");
        return ResponseEntity.status(HttpStatus.OK).body(loansDto);
    }

    @PutMapping
    @Operation(
        summary = "Update Loan API",
        description = "Update Loan API"
    )
    @ApiResponse(responseCode = "200", description = "Loan updated successfully")
    @ApiResponse(responseCode = "400", description = "Invalid request")
    public ResponseEntity<ResponseDto> updateLoanDetails(@Valid @RequestBody LoansDto loansDto) {
        boolean isUpdated = loanService.updateLoan(loansDto);
        if(isUpdated) {
            return ResponseEntity
                    .status(HttpStatus.OK)
                    .body(new ResponseDto(LoansConstants.STATUS_200, LoansConstants.MESSAGE_200));
        }
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ResponseDto(LoansConstants.STATUS_500, LoansConstants.MESSAGE_500));
    }

    @DeleteMapping
    @Operation(
        summary = "Delete Loan API",
        description = "Delete Loan API"
    )
    @ApiResponse(responseCode = "200", description = "Loan deleted successfully")
    @ApiResponse(responseCode = "400", description = "Invalid request")
    public ResponseEntity<ResponseDto> deleteLoanDetails(@RequestParam
                                                                @ValidMobile
                                                                String mobileNumber) {
        boolean isDeleted = loanService.deleteLoan(mobileNumber);
        if(isDeleted) {
            return ResponseEntity
                    .status(HttpStatus.OK)
                    .body(new ResponseDto(LoansConstants.STATUS_200, LoansConstants.MESSAGE_200));
        }
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ResponseDto(LoansConstants.STATUS_500, LoansConstants.MESSAGE_500));
    }
        @GetMapping("/info")
    public ResponseEntity<LoansContactInfoDto> getContactInfo() {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(loansContactInfoDto);
    }   
}
