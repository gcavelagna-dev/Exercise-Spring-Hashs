package com.cavelagna.infra;

import org.springframework.http.HttpStatus;

import java.time.Instant;

public record GlobalErrorMessage(
        HttpStatus status,
        String message,
        Instant timestamp
) {
    public GlobalErrorMessage(HttpStatus status, String message){
        this(status, message, Instant.now());
    }
}
