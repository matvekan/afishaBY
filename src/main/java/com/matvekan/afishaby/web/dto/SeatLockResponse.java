package com.matvekan.afishaby.web.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record SeatLockResponse(
    UUID lockId,
    UUID sessionId,
    UUID seatId,
    UUID userId,
    LocalDateTime lockedUntil
) {
}
