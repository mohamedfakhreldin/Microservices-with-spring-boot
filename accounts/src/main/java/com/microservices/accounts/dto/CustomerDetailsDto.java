package com.microservices.accounts.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(name = "Customer", description = "CustomerDetailsDto")
public class CustomerDetailsDto {
    @Schema(description = "Customer Name", example = "John Doe")
   @NotEmpty(message = "Name can not be empty")
    @Size(min = 5, max = 30, message = "The length of the customer name must be between 5 and 30")
    private String name;
    @Schema(description = "Customer Mobile Number", example = "01145328905")
    @NotNull(message = "Mobile number can not be null")
    @Pattern(regexp = "(^$|[0-9]{10})", message = "Mobile number must be 10 digits")
    private String mobileNumber;
    @Schema(description = "Customer Email Address", example = "example@example.com")
    @NotEmpty(message = "Email address can not be empty")
    @Email(message = "Email address should be valid")
    private String email;
    @Schema(description = "Accounts details of the customer")
    private AccountsDto accountsDto;
    @Schema(description = "Cards details of the customer")
    private CardsDto cardsDto;
    @Schema(description = "Loans details of the customer")
    private LoansDto loansDto;
}
