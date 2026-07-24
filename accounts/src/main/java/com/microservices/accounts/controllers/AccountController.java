package com.microservices.accounts.controllers;

import org.springframework.beans.factory.annotation.Value;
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

import com.microservices.accounts.constants.AccountsConstants;
import com.microservices.accounts.dto.AccountsContactInfoDto;
import com.microservices.accounts.dto.CustomerDto;
import com.microservices.accounts.dto.ResponseDto;
import com.microservices.accounts.services.AccountService;


import jakarta.validation.Valid;
import com.microservices.accounts.validation.ValidMobile;

import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import io.github.resilience4j.retry.annotation.Retry;
import io.opentelemetry.api.trace.Tracer;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Pattern;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

@RestController
@RequestMapping(path = "/api/accounts", produces = "application/json")
@Validated
@RequiredArgsConstructor
@Slf4j
@Tag(
    name = "Accounts CRUD API",
    description = "Accounts microservice CRUD REST API"
)
public class AccountController {
    @Value("${application.details.name:default}")
	private String appName;
    private final AccountService iAccountsService;
    @Autowired
    private final AccountsContactInfoDto accountsContactInfoDto;
    private static final Logger logger = LoggerFactory.getLogger(AccountController.class);
    private final Tracer tracer;
     
    @PostMapping
    @Operation(
        summary = "Create Account API",
        description = "Create Account API"
    )
    @ApiResponse(responseCode = "201", description = "Account created successfully")
    @ApiResponse(responseCode = "400", description = "Invalid request")

    public ResponseEntity<ResponseDto> createAccount(@Valid @RequestBody CustomerDto customerDto) {
        iAccountsService.createAccount(customerDto);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(new ResponseDto(AccountsConstants.STATUS_201, AccountsConstants.MESSAGE_201));
    }
      @GetMapping("/fetch")
      @Operation(
        summary = "Fetch Account API",
        description = "Fetch Account API"
    )
    @ApiResponse(responseCode = "200", description = "Account fetched successfully")
    @ApiResponse(responseCode = "400", description = "Invalid request")
    public ResponseEntity<CustomerDto> fetchAccountDetails(@RequestParam
                                                               @ValidMobile
                                                               String mobileNumber) {
        CustomerDto customerDto = iAccountsService.fetchAccount(mobileNumber);
        return ResponseEntity.status(HttpStatus.OK).body(customerDto);
    }

    @PutMapping
    @Operation(
        summary = "Update Account API",
        description = "Update Account API"
    )
    @ApiResponse(responseCode = "200", description = "Account updated successfully")
    @ApiResponse(responseCode = "400", description = "Invalid request")
    public ResponseEntity<ResponseDto> updateAccountDetails(@Valid @RequestBody CustomerDto customerDto) {
        boolean isUpdated = iAccountsService.updateAccount(customerDto);
        if(isUpdated) {
            return ResponseEntity
                    .status(HttpStatus.OK)
                    .body(new ResponseDto(AccountsConstants.STATUS_200, AccountsConstants.MESSAGE_200));
        }
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ResponseDto(AccountsConstants.STATUS_500, AccountsConstants.MESSAGE_500));
    }

    @DeleteMapping
    @Operation(
        summary = "Delete Account API",
        description = "Delete Account API"
    )
    @ApiResponse(responseCode = "200", description = "Account deleted successfully")
    @ApiResponse(responseCode = "400", description = "Invalid request")
    public ResponseEntity<ResponseDto> deleteAccountDetails(@RequestParam
                                                                @ValidMobile
                                                                String mobileNumber) {
        boolean isDeleted = iAccountsService.deleteAccount(mobileNumber);
        if(isDeleted) {
            return ResponseEntity
                    .status(HttpStatus.OK)
                    .body(new ResponseDto(AccountsConstants.STATUS_200, AccountsConstants.MESSAGE_200));
        }
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ResponseDto(AccountsConstants.STATUS_500, AccountsConstants.MESSAGE_500));
    }
    @Retry(name="getContactInfo",fallbackMethod="getContactInfoFallback")
    @GetMapping("/info")
    public ResponseEntity<AccountsContactInfoDto> getContactInfo() {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(accountsContactInfoDto);
    }
    public ResponseEntity<String> getContactInfoFallback(Throwable throwable) {
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("error in fetching contact info");
    }
    @RateLimiter(name="sayHello",fallbackMethod="sayHelloFallback")
    @GetMapping("/sayHello")
	public ResponseEntity<String> sayHello() {
		return ResponseEntity.ok("hi");
	}
    public ResponseEntity<String> sayHelloFallback(Throwable throwable) {
                logger.debug("getBuildInfoFallback() method Invoked");
        return ResponseEntity
                .status(HttpStatus.OK)
                .body("error in fetching say hello");
    }
}
