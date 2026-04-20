package com.matvekan.afishaby.web.dto;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record SeatLockRequest(
    @NotNull UUID seatId
) {
}
