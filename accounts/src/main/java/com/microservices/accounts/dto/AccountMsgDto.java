package com.microservices.accounts.dto;
public record AccountMsgDto(
        String email,
        Long accountNumber,
        String name,
        String mobileNumber) {

}
