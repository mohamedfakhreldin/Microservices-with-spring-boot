package com.microservices.accounts.dto;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
@Data
@Schema(name = "Cards Schema", description = "Cards Details")
public class CardsDto {
    @Schema(description = "Mobile Number", example = "1234567890")
    private String mobileNumber;
    @Schema(description = "Card Number", example = "1234567890123456")
    private String cardNumber;
    @Schema(description = "Card Type", example = "Credit Card")
    private String cardType;
    @Schema(description = "Total Limit", example = "100000")
    private Long totalLimit;
    @Schema(description = "Amount Used", example = "50000")
    private Long amountUsed;
    @Schema(description = "Available Amount", example = "50000")
    private Long availableAmount;
}
