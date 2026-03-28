package com.gymsaas.common.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;

/**
 * Standard API error response envelope.
 */
@Getter
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ErrorResponse {

    private final String status;
    private final String errorCode;
    private final String message;
    private final Object details;
    private final Instant timestamp;

    public static ErrorResponse of(String errorCode, String message, Object details) {
        return ErrorResponse.builder()
                .status("ERROR")
                .errorCode(errorCode)
                .message(message)
                .details(details)
                .timestamp(Instant.now())
                .build();
    }

    public static ErrorResponse of(String errorCode, String message) {
        return of(errorCode, message, null);
    }
}
