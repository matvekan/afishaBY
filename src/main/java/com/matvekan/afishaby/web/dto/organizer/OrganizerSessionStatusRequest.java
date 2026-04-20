package com.matvekan.afishaby.web.dto.organizer;

import com.matvekan.afishaby.domain.event.SessionStatus;
import jakarta.validation.constraints.NotNull;

public record OrganizerSessionStatusRequest(
    @NotNull SessionStatus status
) {
}
