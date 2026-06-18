package com.microservices.accounts.dto;

import java.time.LocalDateTime;

import org.springframework.http.HttpStatus;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import io.swagger.v3.oas.annotations.media.Schema;
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(name = "ErrorResponse", description = "ErrorResponse")
public class ErrorResponse {
    @Schema(description = "API Path", example = "/api/accounts")
    private String apiPath;
    @Schema(description = "Error Code", example = "400")
    private HttpStatus errorCode;
    @Schema(description = "Error Message", example = "Error Message")
    private String errorMessage;
    @Schema(description = "Error Time", example = "2022-01-01T00:00:00")
    private LocalDateTime errorTime;
}

