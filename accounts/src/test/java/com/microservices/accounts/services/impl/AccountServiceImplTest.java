package com.microservices.accounts.services.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.cloud.stream.function.StreamBridge;

import com.microservices.accounts.constants.AccountsConstants;
import com.microservices.accounts.dto.AccountMsgDto;
import com.microservices.accounts.dto.CustomerDto;
import com.microservices.accounts.entity.account.Account;
import com.microservices.accounts.entity.customer.Customer;
import com.microservices.accounts.exception.CustomerAlreadyExistsException;
import com.microservices.accounts.repository.AccountRepository;
import com.microservices.accounts.repository.CustomerRepository;

@ExtendWith(MockitoExtension.class)
class AccountServiceImplTest {

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private AccountRepository accountsRepository;

    @Mock
    private StreamBridge streamBridge;

    @InjectMocks
    private AccountServiceImpl accountService;

    @Test
    void createAccount_shouldSaveCustomerAndAccount_whenCustomerDoesNotExist() {
        CustomerDto customerDto = new CustomerDto();
        customerDto.setName("John Doe");
        customerDto.setMobileNumber("1234567890");
        customerDto.setEmail("john@example.com");

        when(customerRepository.findByMobileNumber("1234567890")).thenReturn(Optional.empty());

        Customer savedCustomer = new Customer();
        savedCustomer.setCustomerId(10L);
        savedCustomer.setName(customerDto.getName());
        savedCustomer.setMobileNumber(customerDto.getMobileNumber());
        savedCustomer.setEmail(customerDto.getEmail());
        when(customerRepository.save(any(Customer.class))).thenReturn(savedCustomer);
        when(streamBridge.send(eq("sendCommunication-out-0"), any(AccountMsgDto.class))).thenReturn(true);

        accountService.createAccount(customerDto);

        verify(customerRepository).save(any(Customer.class));

        ArgumentCaptor<Account> accountCaptor = ArgumentCaptor.forClass(Account.class);
        verify(accountsRepository).save(accountCaptor.capture());

        Account savedAccount = accountCaptor.getValue();
        assertNotNull(savedAccount.getAccountNumber());
        assertEquals(10L, savedAccount.getCustomerId());
        assertEquals(AccountsConstants.SAVINGS, savedAccount.getAccountType());
        assertEquals(AccountsConstants.ADDRESS, savedAccount.getBranchAddress());
        verify(streamBridge).send(eq("sendCommunication-out-0"), any(AccountMsgDto.class));
    }

    @Test
    void createAccount_shouldThrowException_whenCustomerAlreadyExists() {
        CustomerDto customerDto = new CustomerDto();
        customerDto.setName("John Doe");
        customerDto.setMobileNumber("1234567890");
        customerDto.setEmail("john@example.com");

        when(customerRepository.findByMobileNumber("1234567890")).thenReturn(Optional.of(new Customer()));

        assertThrows(CustomerAlreadyExistsException.class, () -> accountService.createAccount(customerDto));
    }

    @Test
    void fetchAccount_shouldReturnCustomerWithAccountDetails() {
        Customer customer = new Customer();
        customer.setCustomerId(15L);
        customer.setName("Jane Doe");
        customer.setMobileNumber("0987654321");
        customer.setEmail("jane@example.com");

        Account account = new Account();
        account.setAccountNumber(2222222222L);
        account.setCustomerId(15L);
        account.setAccountType(AccountsConstants.SAVINGS);
        account.setBranchAddress(AccountsConstants.ADDRESS);

        when(customerRepository.findByMobileNumber("0987654321")).thenReturn(Optional.of(customer));
        when(accountsRepository.findByCustomerId(15L)).thenReturn(Optional.of(account));

        var result = accountService.fetchAccount("0987654321");

        assertEquals("Jane Doe", result.getName());
        assertEquals("0987654321", result.getMobileNumber());
        assertEquals(2222222222L, result.getAccountsDto().getAccountNumber());
        assertEquals(AccountsConstants.SAVINGS, result.getAccountsDto().getAccountType());
    }
}
