package com.microservices.accounts.dto;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
@Data
@Schema(name = "Account Schema", description = "Account Details")
public class AccountsDto {
    @Schema(description = "Account Number", example = "3215498765")
    private Long accountNumber;
    @Schema(description = "Customer ID", example = "1234567890")
    private Long customerId;
    @Schema(description = "Account Type", example = "Savings")
    private String accountType;
    @Schema(description = "Branch Address", example = "123 Main St")
    private String branchAddress;
}
