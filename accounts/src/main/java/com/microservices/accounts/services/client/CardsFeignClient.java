package com.microservices.accounts.services.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

import com.microservices.accounts.dto.CardsDto;
import com.microservices.accounts.validation.ValidMobile;

@FeignClient(name = "cards")
public interface CardsFeignClient {
    @GetMapping(value = "/api/cards/fetch", consumes = "application/json")
    public ResponseEntity<CardsDto> fetchCard(@RequestParam  String mobileNumber);
}
