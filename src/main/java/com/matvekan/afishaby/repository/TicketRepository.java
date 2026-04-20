package com.matvekan.afishaby.repository;

import com.matvekan.afishaby.domain.order.Ticket;
import com.matvekan.afishaby.domain.order.TicketStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface TicketRepository extends JpaRepository<Ticket, UUID> {
    boolean existsBySession_IdAndSeat_IdAndStatusIn(UUID sessionId, UUID seatId, Collection<TicketStatus> statuses);

    List<Ticket> findAllByOrder_Id(UUID orderId);

    List<Ticket> findAllByOrder_User_IdAndStatus(UUID userId, TicketStatus status);
}
