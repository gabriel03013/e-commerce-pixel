package com.example.ecommerce.domain.user;

public record UserResponseDTO(
        long id,
        String email,
        String name,
        UserRole role
) {
}

