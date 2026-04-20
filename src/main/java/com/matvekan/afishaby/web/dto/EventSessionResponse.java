package com.matvekan.afishaby.web.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record EventSessionResponse(
    UUID sessionId,
    UUID eventId,
    String title,
    String category,
    String city,
    String venue,
    String hall,
    LocalDateTime startsAt,
    LocalDateTime endsAt,
    BigDecimal basePrice,
    String currency
) {
}
