package com.microservices.cards.controllers;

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

import com.microservices.cards.constants.CardsConstants;
import com.microservices.cards.dto.CardsContactInfoDto;
import com.microservices.cards.dto.CardsDto;
import com.microservices.cards.dto.ResponseDto;
import com.microservices.cards.services.CardService;

@ExtendWith(MockitoExtension.class)
class CardControllerTest {

    @Mock
    private CardService cardService;

    @Mock
    private CardsContactInfoDto cardsContactInfoDto;

    private CardController cardController;

    @BeforeEach
    void setUp() {
        cardController = new CardController(cardService, cardsContactInfoDto, null);
    }

    @Test
    void createCard_shouldReturn201() {
        doNothing().when(cardService).createCard("1234567890");

        ResponseEntity<ResponseDto> response = cardController.createCard("1234567890");

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(CardsConstants.STATUS_201, response.getBody().getStatusCode());
    }

    @Test
    void fetchCard_shouldReturnCardDto() {
        CardsDto expected = new CardsDto();
        expected.setCardNumber("1234567890123456");
        expected.setMobileNumber("1234567890");

        when(cardService.fetchCard("1234567890")).thenReturn(expected);

        ResponseEntity<CardsDto> response = cardController.fetchCard("1234567890");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("1234567890123456", response.getBody().getCardNumber());
    }

    @Test
    void getContactInfo_shouldReturnContactInfo() {
        ResponseEntity<CardsContactInfoDto> response = cardController.getContactInfo();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
    }
}
