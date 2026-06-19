package com.microservices.cards.services;

import org.springframework.stereotype.Service;

import com.microservices.cards.dto.CardsDto;
import com.microservices.cards.dto.ResponseDto;


public interface CardService {
    /**
     * @param mobileNumber - Mobile Number of the Customer
     */
    public void createCard(String mobileNumber);
    /**
     * @param mobileNumber - Input Mobile Number
     * @return Card Details based on a given mobileNumber
     */
    public CardsDto fetchCard(String mobileNumber);
    /**
     * @param cardsDto - Card Details to update
     * @return boolean indicating if the card was updated successfully
     */
    public boolean updateCard(CardsDto cardsDto);
    /**
     * @param mobileNumber - Input Mobile Number
     * @return boolean indicating if the card was deleted successfully
     */
    public boolean deleteCard(String mobileNumber);
}
