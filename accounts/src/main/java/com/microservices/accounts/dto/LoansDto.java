package com.microservices.accounts.dto;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(name = "Loans Schema", description = "Loans Details")
public class LoansDto {
    @Schema(description = "Mobile Number", example = "1234567890")
    private String mobileNumber;
    @Schema(description = "Loan Number", example = "1234567890")
    private String loanNumber;
    @Schema(description = "Loan Type", example = "Savings")
    private String loanType;
    @Schema(description = "Total Loan Amount", example = "1234567890")
    private String totalLoan;
    @Schema(description = "Amount Paid", example = "1234567890")
    private String amountPaid;
    @Schema(description = "Outstanding Amount", example = "1234567890")
    private String outstandingAmount;
}
