package com.matvekan.afishaby.web;

import com.matvekan.afishaby.common.api.ApiResponse;
import com.matvekan.afishaby.service.TicketQueryService;
import com.matvekan.afishaby.web.dto.ticket.IssuedTicketResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/tickets")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('USER','ORGANIZER','ADMIN')")
public class TicketController {

    private final TicketQueryService ticketQueryService;

    @GetMapping("/my")
    public ApiResponse<List<IssuedTicketResponse>> myTickets(Authentication authentication) {
        return ApiResponse.of("Issued tickets fetched", ticketQueryService.findMyIssuedTickets(authentication.getName()));
    }
}
