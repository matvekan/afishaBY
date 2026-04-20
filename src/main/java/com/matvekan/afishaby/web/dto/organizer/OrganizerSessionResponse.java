package com.matvekan.afishaby.web.dto.organizer;

import com.matvekan.afishaby.domain.event.SessionStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record OrganizerSessionResponse(
    UUID id,
    UUID eventId,
    UUID hallId,
    String hallName,
    LocalDateTime startsAt,
    LocalDateTime endsAt,
    BigDecimal basePrice,
    String currency,
    SessionStatus status
) {
}
