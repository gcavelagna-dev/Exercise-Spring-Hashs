package com.cavelagna.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record UserRequest(
        @NotBlank(message = "Name is required")
        String name,

        @NotBlank(message = "Email is required")
        @Email(message = "Email must be valid")
        String email,

        @Positive
        @NotNull(message = "Wage is required")
        @DecimalMin(value = "0.0", inclusive = true, message = "Wage cannot be negative")
        BigDecimal wage

) {
}
