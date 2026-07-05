package com.microservices.accounts.controllers;

import org.springframework.web.bind.annotation.RestController;

import com.microservices.accounts.dto.CustomerDetailsDto;
import com.microservices.accounts.services.ICustomerService;
import com.microservices.accounts.validation.ValidMobile;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.apache.hc.core5.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RestController;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping(path = "/api/accounts", produces = "application/json")
@Validated
@RequiredArgsConstructor
@Slf4j
@Tag(
    name = "CustomerDetails",
    description = "CustomerDetails microservice CRUD REST API"
)   

public class CustomerController {
    private final ICustomerService iCustomerService;
    @GetMapping("/customer")
    public ResponseEntity<CustomerDetailsDto> fetchCustomerDetails(@RequestParam
                                                               @ValidMobile
                                                               String mobileNumber) {
        CustomerDetailsDto customerDetailsDto = iCustomerService.fetchCustomerDetails(mobileNumber);
        return ResponseEntity.status(HttpStatus.SC_OK).body(customerDetailsDto);
    }
}
