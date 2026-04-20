package com.matvekan.afishaby.web.dto.organizer;

import com.matvekan.afishaby.domain.event.EventStatus;

import java.time.LocalDateTime;
import java.util.UUID;

public record OrganizerEventResponse(
    UUID id,
    String title,
    String description,
    String category,
    EventStatus status,
    LocalDateTime startsSaleAt,
    LocalDateTime endsSaleAt,
    LocalDateTime createdAt
) {
}
