package com.microservices.accounts.controllers;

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

import com.microservices.accounts.constants.AccountsConstants;
import com.microservices.accounts.dto.AccountsContactInfoDto;
import com.microservices.accounts.dto.CustomerDto;
import com.microservices.accounts.dto.ResponseDto;
import com.microservices.accounts.services.AccountService;

@ExtendWith(MockitoExtension.class)
class AccountControllerTest {

    @Mock
    private AccountService accountService;

    @Mock
    private AccountsContactInfoDto accountsContactInfoDto;

    private AccountController accountController;

    @BeforeEach
    void setUp() {
        accountController = new AccountController(accountService, accountsContactInfoDto, null);
    }

    @Test
    void createAccount_shouldReturn201() {
        CustomerDto dto = new CustomerDto();
        dto.setName("John Doe");
        dto.setMobileNumber("1234567890");
        dto.setEmail("john@example.com");

        doNothing().when(accountService).createAccount(any(CustomerDto.class));

        ResponseEntity<ResponseDto> response = accountController.createAccount(dto);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(AccountsConstants.STATUS_201, response.getBody().getStatusCode());
    }

    @Test
    void fetchAccount_shouldReturnCustomerDto() {
        CustomerDto expected = new CustomerDto();
        expected.setName("Jane Doe");
        expected.setMobileNumber("9876543210");
        expected.setEmail("jane@example.com");

        when(accountService.fetchAccount("9876543210")).thenReturn(expected);

        ResponseEntity<CustomerDto> response = accountController.fetchAccountDetails("9876543210");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Jane Doe", response.getBody().getName());
    }

    @Test
    void getContactInfo_shouldReturnContactInfo() {
        ResponseEntity<AccountsContactInfoDto> response = accountController.getContactInfo();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
    }
}
