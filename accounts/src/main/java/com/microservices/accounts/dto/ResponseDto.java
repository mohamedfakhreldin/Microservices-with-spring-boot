package com.microservices.accounts.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import io.swagger.v3.oas.annotations.media.Schema;
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(name = "Response", description = "ResponseDto")
public class ResponseDto {
    @Schema(description = "Status Code", example = "200")
    private String statusCode;
    @Schema(description = "Message", example = "Message")
    private String message;
}

