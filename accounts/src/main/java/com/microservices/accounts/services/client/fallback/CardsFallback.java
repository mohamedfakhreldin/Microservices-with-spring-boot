package com.microservices.accounts.services.client.fallback;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import com.microservices.accounts.dto.CardsDto;
import com.microservices.accounts.services.client.CardsFeignClient;

@Component
public class CardsFallback implements CardsFeignClient {

    @Override
    public ResponseEntity<CardsDto> fetchCard(String mobileNumber) {
        return null;
    }
}
