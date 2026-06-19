package com.microservices.cards.mapper;

import com.microservices.cards.dto.CardsDto;
import com.microservices.cards.entity.card.Card;

public class CardMapper {
    public static CardsDto mapToCardDto(Card card, CardsDto cardsDto) {
        cardsDto.setMobileNumber(card.getMobileNumber());
        cardsDto.setCardNumber(card.getCardNumber());
        cardsDto.setCardType(card.getCardType());
        cardsDto.setTotalLimit(card.getTotalLimit());
        cardsDto.setAmountUsed(card.getAmountUsed());
        cardsDto.setAvailableAmount(card.getAvailableAmount());
        return cardsDto;
    }

    public static Card mapToCard(CardsDto cardsDto, Card card) {
        card.setMobileNumber(cardsDto.getMobileNumber());
        card.setCardNumber(cardsDto.getCardNumber());
        card.setCardType(cardsDto.getCardType());
        card.setTotalLimit(cardsDto.getTotalLimit());
        card.setAmountUsed(cardsDto.getAmountUsed());
        card.setAvailableAmount(cardsDto.getAvailableAmount());
        return card;
    }

}