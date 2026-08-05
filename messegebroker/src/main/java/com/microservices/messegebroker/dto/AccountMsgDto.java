package com.microservices.messegebroker.dto;
public record AccountMsgDto(
        String email,
        Long accountNumber,
        String name,
        String mobileNumber) {

}
