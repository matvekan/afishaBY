package com.matvekan.afishaby.web.dto.organizer;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record OrganizerEventRequest(
    @NotBlank @Size(min = 3, max = 255) String title,
    @Size(max = 5000) String description,
    @NotBlank @Size(min = 2, max = 100) String category,
    @NotNull LocalDateTime startsSaleAt,
    @NotNull LocalDateTime endsSaleAt
) {
}
