package com.microservices.accounts.services.impl;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.microservices.accounts.dto.AccountsDto;
import com.microservices.accounts.dto.CardsDto;
import com.microservices.accounts.dto.CustomerDetailsDto;
import com.microservices.accounts.dto.LoansDto;
import com.microservices.accounts.entity.account.Account;
import com.microservices.accounts.entity.customer.Customer;
import com.microservices.accounts.exception.ResourceNotFoundException;
import com.microservices.accounts.mapper.AccountMapper;
import com.microservices.accounts.mapper.CustomerMapper;
import com.microservices.accounts.repository.AccountRepository;
import com.microservices.accounts.repository.CustomerRepository;
import com.microservices.accounts.services.ICustomerService;
import com.microservices.accounts.services.client.CardsFeignClient;
import com.microservices.accounts.services.client.LoansFeignClient;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CustomerService implements ICustomerService {
    private final AccountRepository accountsRepository;
    private final CustomerRepository customerRepository;
    private final CardsFeignClient cardsFeignClient;
    private final LoansFeignClient loansFeignClient;
    @Override
    public CustomerDetailsDto fetchCustomerDetails(String mobileNumber) {
        Customer customer = customerRepository.findByMobileNumber(mobileNumber).orElseThrow(
            () -> new ResourceNotFoundException("Customer", "mobileNumber", mobileNumber)
        );
        Account account = accountsRepository.findByCustomerId(customer.getCustomerId()).orElseThrow(
            () -> new ResourceNotFoundException("Account", "customerId", customer.getCustomerId().toString())
        );   
        CustomerDetailsDto customerDetailsDto  = CustomerMapper.mapToCustomerDetailsDto(customer, new CustomerDetailsDto());
        customerDetailsDto.setAccountsDto(AccountMapper.mapToAccountsDto(account, new AccountsDto()));
        ResponseEntity<CardsDto> cardsDto = cardsFeignClient.fetchCard(mobileNumber);
        ResponseEntity<LoansDto> loansDto = loansFeignClient.fetchLoansDetails(mobileNumber);
        if(null != cardsDto) {
            customerDetailsDto.setCardsDto(cardsDto.getBody());
        }
        if(null != loansDto) {
            customerDetailsDto.setLoansDto(loansDto.getBody());
        }
        return customerDetailsDto;
    }

}
