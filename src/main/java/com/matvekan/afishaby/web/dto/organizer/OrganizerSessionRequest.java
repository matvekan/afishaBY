package com.matvekan.afishaby.web.dto.organizer;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record OrganizerSessionRequest(
    @NotNull UUID hallId,
    @NotNull LocalDateTime startsAt,
    @NotNull LocalDateTime endsAt,
    @NotNull @DecimalMin(value = "0.01") BigDecimal basePrice,
    @NotBlank @Size(min = 3, max = 3) String currency
) {
}
