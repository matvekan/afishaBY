package com.matvekan.afishaby.web;

import com.matvekan.afishaby.common.api.ApiResponse;
import com.matvekan.afishaby.common.api.PagedResult;
import com.matvekan.afishaby.service.OrganizerManagementService;
import com.matvekan.afishaby.web.dto.organizer.OrganizerEventRequest;
import com.matvekan.afishaby.web.dto.organizer.OrganizerEventResponse;
import com.matvekan.afishaby.web.dto.organizer.OrganizerEventStatusRequest;
import com.matvekan.afishaby.web.dto.organizer.OrganizerSessionRequest;
import com.matvekan.afishaby.web.dto.organizer.OrganizerSessionResponse;
import com.matvekan.afishaby.web.dto.organizer.OrganizerSessionStatusRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/organizer")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ORGANIZER','ADMIN')")
public class OrganizerManagementController {

    private final OrganizerManagementService organizerManagementService;

    @GetMapping("/events")
    public ApiResponse<PagedResult<OrganizerEventResponse>> findEvents(
        Authentication authentication,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size
    ) {
        return ApiResponse.of(
            "Organizer events fetched",
            organizerManagementService.findOrganizerEvents(authentication.getName(), page, size)
        );
    }

    @GetMapping("/events/{eventId}")
    public ApiResponse<OrganizerEventResponse> findEvent(
        Authentication authentication,
        @PathVariable UUID eventId
    ) {
        return ApiResponse.of(
            "Organizer event fetched",
            organizerManagementService.findEvent(authentication.getName(), eventId)
        );
    }

    @PostMapping("/events")
    public ApiResponse<OrganizerEventResponse> createEvent(
        Authentication authentication,
        @Valid @RequestBody OrganizerEventRequest request
    ) {
        return ApiResponse.of(
            "Event created",
            organizerManagementService.createEvent(authentication.getName(), request)
        );
    }

    @PutMapping("/events/{eventId}")
    public ApiResponse<OrganizerEventResponse> updateEvent(
        Authentication authentication,
        @PathVariable UUID eventId,
        @Valid @RequestBody OrganizerEventRequest request
    ) {
        return ApiResponse.of(
            "Event updated",
            organizerManagementService.updateEvent(authentication.getName(), eventId, request)
        );
    }

    @PatchMapping("/events/{eventId}/status")
    public ApiResponse<OrganizerEventResponse> updateEventStatus(
        Authentication authentication,
        @PathVariable UUID eventId,
        @Valid @RequestBody OrganizerEventStatusRequest request
    ) {
        return ApiResponse.of(
            "Event status updated",
            organizerManagementService.updateEventStatus(authentication.getName(), eventId, request.status())
        );
    }

    @DeleteMapping("/events/{eventId}")
    public ApiResponse<Void> deleteEvent(
        Authentication authentication,
        @PathVariable UUID eventId
    ) {
        organizerManagementService.deleteEvent(authentication.getName(), eventId);
        return ApiResponse.of("Event deleted", null);
    }

    @GetMapping("/events/{eventId}/sessions")
    public ApiResponse<PagedResult<OrganizerSessionResponse>> findSessions(
        Authentication authentication,
        @PathVariable UUID eventId,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size
    ) {
        return ApiResponse.of(
            "Event sessions fetched",
            organizerManagementService.findEventSessions(authentication.getName(), eventId, page, size)
        );
    }

    @PostMapping("/events/{eventId}/sessions")
    public ApiResponse<OrganizerSessionResponse> createSession(
        Authentication authentication,
        @PathVariable UUID eventId,
        @Valid @RequestBody OrganizerSessionRequest request
    ) {
        return ApiResponse.of(
            "Session created",
            organizerManagementService.createSession(authentication.getName(), eventId, request)
        );
    }

    @PutMapping("/events/{eventId}/sessions/{sessionId}")
    public ApiResponse<OrganizerSessionResponse> updateSession(
        Authentication authentication,
        @PathVariable UUID eventId,
        @PathVariable UUID sessionId,
        @Valid @RequestBody OrganizerSessionRequest request
    ) {
        return ApiResponse.of(
            "Session updated",
            organizerManagementService.updateSession(authentication.getName(), eventId, sessionId, request)
        );
    }

    @PatchMapping("/events/{eventId}/sessions/{sessionId}/status")
    public ApiResponse<OrganizerSessionResponse> updateSessionStatus(
        Authentication authentication,
        @PathVariable UUID eventId,
        @PathVariable UUID sessionId,
        @Valid @RequestBody OrganizerSessionStatusRequest request
    ) {
        return ApiResponse.of(
            "Session status updated",
            organizerManagementService.updateSessionStatus(authentication.getName(), eventId, sessionId, request.status())
        );
    }

    @DeleteMapping("/events/{eventId}/sessions/{sessionId}")
    public ApiResponse<Void> deleteSession(
        Authentication authentication,
        @PathVariable UUID eventId,
        @PathVariable UUID sessionId
    ) {
        organizerManagementService.deleteSession(authentication.getName(), eventId, sessionId);
        return ApiResponse.of("Session deleted", null);
    }
}
