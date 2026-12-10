package com.cavelagna.dto;

import com.cavelagna.entity.User;

import java.math.BigDecimal;

public record UserResponse(
        Long id,
        BigDecimal wage,
        String name,
        String email
) {
    public static UserResponse from(User user){
        if (user == null){
            return null;
        }
        return new UserResponse(
                user.getId(),
                user.getWage(),
                user.getName(),
                user.getEmail()
        );
    }
}
