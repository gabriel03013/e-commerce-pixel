package com.example.ecommerce.domain.user;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;

public record RegisterUserDTO(

        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email")
        String email,

        @NotBlank(message = "Password is required")
        String password,

        @NotBlank(message = "User name is required")
        String name,

        @NotNull(message = "Role is required")
        UserRole role
) {}
