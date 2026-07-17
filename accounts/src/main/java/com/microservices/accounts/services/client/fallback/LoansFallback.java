package com.microservices.accounts.services.client.fallback;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import com.microservices.accounts.dto.LoansDto;
import com.microservices.accounts.services.client.LoansFeignClient;

@Component
public class LoansFallback implements LoansFeignClient {

    @Override
    public ResponseEntity<LoansDto> fetchLoansDetails(String mobileNumber) {
        return null;
    }
}
