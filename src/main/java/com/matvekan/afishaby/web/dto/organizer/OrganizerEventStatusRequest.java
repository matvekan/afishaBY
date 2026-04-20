package com.matvekan.afishaby.web.dto.organizer;

import com.matvekan.afishaby.domain.event.EventStatus;
import jakarta.validation.constraints.NotNull;

public record OrganizerEventStatusRequest(
    @NotNull EventStatus status
) {
}
