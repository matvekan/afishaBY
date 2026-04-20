package com.matvekan.afishaby.web;

import com.matvekan.afishaby.common.api.ApiResponse;
import com.matvekan.afishaby.service.SeatReservationService;
import com.matvekan.afishaby.web.dto.SeatLockRequest;
import com.matvekan.afishaby.web.dto.SeatLockResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/sessions")
@RequiredArgsConstructor
public class SeatReservationController {

    private final SeatReservationService seatReservationService;

    @PostMapping("/{sessionId}/locks")
    @PreAuthorize("hasAnyRole('USER','ORGANIZER','ADMIN')")
    public ApiResponse<SeatLockResponse> lockSeat(
        @PathVariable UUID sessionId,
        @Valid @RequestBody SeatLockRequest request,
        Authentication authentication
    ) {
        SeatLockResponse response = seatReservationService.lockSeat(sessionId, request.seatId(), authentication.getName());
        return ApiResponse.of("Seat locked", response);
    }
}
