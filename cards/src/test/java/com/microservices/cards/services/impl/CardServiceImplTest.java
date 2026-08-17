package com.microservices.cards.services.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.microservices.cards.constants.CardsConstants;
import com.microservices.cards.dto.CardsDto;
import com.microservices.cards.entity.card.Card;
import com.microservices.cards.exception.CardAlreadyExistsException;
import com.microservices.cards.repository.CardRepository;

@ExtendWith(MockitoExtension.class)
class CardServiceImplTest {

    @Mock
    private CardRepository cardRepository;

    @InjectMocks
    private CardServiceImpl cardService;

    @Test
    void createCard_shouldSaveNewCard_whenCardDoesNotExist() {
        when(cardRepository.findByMobileNumber("1112223333")).thenReturn(Optional.empty());

        cardService.createCard("1112223333");

        ArgumentCaptor<Card> cardCaptor = ArgumentCaptor.forClass(Card.class);
        verify(cardRepository).save(cardCaptor.capture());

        Card savedCard = cardCaptor.getValue();
        assertEquals("1112223333", savedCard.getMobileNumber());
        assertNotNull(savedCard.getCardNumber());
        assertEquals(CardsConstants.CREDIT_CARD, savedCard.getCardType());
        assertEquals(CardsConstants.NEW_CARD_LIMIT, savedCard.getTotalLimit());
        assertEquals(0L, savedCard.getAmountUsed());
        assertEquals(CardsConstants.NEW_CARD_LIMIT, savedCard.getAvailableAmount());
    }

    @Test
    void createCard_shouldThrowException_whenCardAlreadyExists() {
        when(cardRepository.findByMobileNumber("1112223333")).thenReturn(Optional.of(new Card()));

        assertThrows(CardAlreadyExistsException.class, () -> cardService.createCard("1112223333"));
    }

    @Test
    void fetchCard_shouldReturnCardDetails() {
        Card card = new Card();
        card.setMobileNumber("5556667777");
        card.setCardNumber("1234567890123456");
        card.setCardType(CardsConstants.CREDIT_CARD);
        card.setTotalLimit(CardsConstants.NEW_CARD_LIMIT);
        card.setAmountUsed(4000L);
        card.setAvailableAmount(96000L);

        when(cardRepository.findByMobileNumber("5556667777")).thenReturn(Optional.of(card));

        CardsDto result = cardService.fetchCard("5556667777");

        assertEquals("5556667777", result.getMobileNumber());
        assertEquals("1234567890123456", result.getCardNumber());
        assertEquals(CardsConstants.CREDIT_CARD, result.getCardType());
        assertEquals(CardsConstants.NEW_CARD_LIMIT, result.getTotalLimit());
        assertEquals(4000L, result.getAmountUsed());
        assertEquals(96000L, result.getAvailableAmount());
    }

    @Test
    void updateCard_shouldPersistUpdatedCard() {
        CardsDto cardsDto = new CardsDto();
        cardsDto.setCardNumber("1234567890123456");
        cardsDto.setMobileNumber("7778889999");
        cardsDto.setCardType(CardsConstants.CREDIT_CARD);
        cardsDto.setTotalLimit(200000L);
        cardsDto.setAmountUsed(50000L);
        cardsDto.setAvailableAmount(150000L);

        Card existingCard = new Card();
        existingCard.setCardNumber("1234567890123456");
        existingCard.setMobileNumber("old-number");

        when(cardRepository.findByCardNumber("1234567890123456")).thenReturn(Optional.of(existingCard));

        boolean updated = cardService.updateCard(cardsDto);

        assertEquals(true, updated);
        verify(cardRepository).save(existingCard);
        assertEquals("7778889999", existingCard.getMobileNumber());
        assertEquals(200000L, existingCard.getTotalLimit());
    }
}
