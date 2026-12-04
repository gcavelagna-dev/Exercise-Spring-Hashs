package com.cavelagna.infra;

import org.springframework.http.HttpStatus;

public record GlobalErrorMessage(HttpStatus status, String message) {
}
