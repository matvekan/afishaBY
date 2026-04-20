package com.matvekan.afishaby.service;

import com.matvekan.afishaby.common.error.NotFoundException;
import com.matvekan.afishaby.domain.order.Ticket;
import com.matvekan.afishaby.domain.order.TicketStatus;
import com.matvekan.afishaby.domain.user.User;
import com.matvekan.afishaby.repository.TicketRepository;
import com.matvekan.afishaby.repository.UserRepository;
import com.matvekan.afishaby.web.dto.ticket.IssuedTicketResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TicketQueryService {

    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public List<IssuedTicketResponse> findMyIssuedTickets(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
            .orElseThrow(() -> new NotFoundException("User not found: " + userEmail));

        List<Ticket> tickets = ticketRepository.findAllByOrder_User_IdAndStatus(user.getId(), TicketStatus.ISSUED);
        return tickets.stream().map(this::toResponse).toList();
    }

    private IssuedTicketResponse toResponse(Ticket ticket) {
        return new IssuedTicketResponse(
            ticket.getId(),
            ticket.getOrder().getId(),
            ticket.getSession().getId(),
            ticket.getSession().getEvent().getTitle(),
            ticket.getSession().getStartsAt(),
            ticket.getSession().getHall().getVenue().getName(),
            ticket.getSession().getHall().getName(),
            ticket.getSeat().getRowNumber(),
            ticket.getSeat().getSeatNumber(),
            ticket.getPrice(),
            ticket.getSession().getCurrency(),
            ticket.getQrCode()
        );
    }
}
