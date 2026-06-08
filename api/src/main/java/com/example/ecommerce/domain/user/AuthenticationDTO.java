package com.example.ecommerce.domain.user;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Email;

public record AuthenticationDTO(

        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email")
        String email,

        @NotBlank(message = "Password is required")
        String password
) {}