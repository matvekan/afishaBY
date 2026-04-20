package com.matvekan.afishaby.web;

import com.matvekan.afishaby.common.api.ApiResponse;
import com.matvekan.afishaby.common.api.PagedResult;
import com.matvekan.afishaby.service.EventSessionService;
import com.matvekan.afishaby.web.dto.EventSessionResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/v1/sessions")
@RequiredArgsConstructor
public class EventSessionController {

    private final EventSessionService eventSessionService;

    @GetMapping
    public ApiResponse<PagedResult<EventSessionResponse>> findSessions(
        @RequestParam(required = false) String city,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size
    ) {
        return ApiResponse.of(
            "Published sessions fetched",
            eventSessionService.findPublishedSessions(city, fromDate, toDate, page, size)
        );
    }
}
