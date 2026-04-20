package com.matvekan.afishaby.web.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
    @Email @NotBlank String email,
    @NotBlank @Size(min = 8, max = 100) String password,
    @NotBlank @Size(min = 2, max = 80) String firstName,
    @NotBlank @Size(min = 2, max = 80) String lastName,
    @Size(max = 30) String phone
) {
}
