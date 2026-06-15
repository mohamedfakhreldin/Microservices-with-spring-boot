package com.microservices.accounts.services;

import org.springframework.stereotype.Service;

import com.microservices.accounts.dto.CustomerDto;
import com.microservices.accounts.dto.ResponseDto;


public interface AccountService {
    
    public void createAccount(CustomerDto customerDto);
    public CustomerDto fetchAccount(String mobileNumber);
    public boolean updateAccount(CustomerDto customerDto);
    public boolean deleteAccount(String mobileNumber);
}
