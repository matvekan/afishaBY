package com.matvekan.afishaby.web.dto.auth;

import java.util.Set;
import java.util.UUID;

public record CurrentUserResponse(
    UUID id,
    String email,
    String firstName,
    String lastName,
    String phone,
    String status,
    Set<String> roles
) {
}
