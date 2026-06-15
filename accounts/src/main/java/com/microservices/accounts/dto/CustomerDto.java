package com.microservices.accounts.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Getter
public class CustomerDto {
    private String name;
    private String mobileNumber;
    private String email;
    private AccountsDto accountsDto;
}
