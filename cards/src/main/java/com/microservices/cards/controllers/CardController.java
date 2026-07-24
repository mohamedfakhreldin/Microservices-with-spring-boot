package com.microservices.cards.controllers;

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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import com.microservices.cards.constants.CardsConstants;
import com.microservices.cards.dto.CardsContactInfoDto;
import com.microservices.cards.dto.CardsDto;
import com.microservices.cards.dto.ResponseDto;
import com.microservices.cards.services.CardService;


import jakarta.validation.Valid;
import com.microservices.cards.validation.ValidMobile;

import io.opentelemetry.api.trace.Tracer;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping(path = "/api/cards", produces = "application/json")
@Validated
@RequiredArgsConstructor
@Slf4j
@Tag(
    name = "Cards CRUD API",
    description = "Cards microservice CRUD REST API"
)
public class CardController {
    private final CardService cardService;
    @Autowired
    private final CardsContactInfoDto cardsContactInfoDto;
    private static final Logger logger = LoggerFactory.getLogger(CardController.class);
    private final Tracer tracer;
    @PostMapping
    @Operation(
        summary = "Create Card API",
        description = "Create Card API"
    )
    @ApiResponse(responseCode = "201", description = "Card created successfully")
    @ApiResponse(responseCode = "400", description = "Invalid request")

    public ResponseEntity<ResponseDto> createCard(@Valid @RequestParam 
                                                                @ValidMobile 
                                                                String mobileNumber) {
        logger.debug("createCard method started");
        cardService.createCard(mobileNumber);
        logger.debug("createCard method ended");
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(new ResponseDto(CardsConstants.STATUS_201, CardsConstants.MESSAGE_201));
    }
    @Operation(
        summary = "Fetch Card API",
        description = "Fetch Card API"
    )
    @ApiResponse(responseCode = "200", description = "Card fetched successfully")
    @ApiResponse(responseCode = "400", description = "Invalid request")
    @GetMapping("/fetch")
    public ResponseEntity<CardsDto> fetchCard(@RequestParam
                                                               @ValidMobile
                                                               String mobileNumber) {
        CardsDto cardDto = cardService.fetchCard(mobileNumber);
        return ResponseEntity.status(HttpStatus.OK).body(cardDto);
    }

    @PutMapping
    @Operation(
        summary = "Update Card API",
        description = "Update Card API"
    )
    @ApiResponse(responseCode = "200", description = "Card updated successfully")
    @ApiResponse(responseCode = "400", description = "Invalid request")
    public ResponseEntity<ResponseDto> updateCardDetails(@Valid @RequestBody CardsDto cardDto) {
        boolean isUpdated = cardService.updateCard(cardDto);
        if(isUpdated) {
            return ResponseEntity
                    .status(HttpStatus.OK)
                    .body(new ResponseDto(CardsConstants.STATUS_200, CardsConstants.MESSAGE_200));
        }
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ResponseDto(CardsConstants.STATUS_500, CardsConstants.MESSAGE_500));
    }

    @DeleteMapping
    @Operation(
        summary = "Delete Card API",
        description = "Delete Card API"
    )
    @ApiResponse(responseCode = "200", description = "Card deleted successfully")
    @ApiResponse(responseCode = "400", description = "Invalid request")
    public ResponseEntity<ResponseDto> deleteCardDetails(@RequestParam
                                                                @ValidMobile
                                                                String mobileNumber) {
        boolean isDeleted = cardService.deleteCard(mobileNumber);
        if(isDeleted) {
            return ResponseEntity
                    .status(HttpStatus.OK)
                    .body(new ResponseDto(CardsConstants.STATUS_200, CardsConstants.MESSAGE_200));
        }
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ResponseDto(CardsConstants.STATUS_500, CardsConstants.MESSAGE_500));
    }
        @GetMapping("/info")
    public ResponseEntity<CardsContactInfoDto> getContactInfo() {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(cardsContactInfoDto);
    }       
}
