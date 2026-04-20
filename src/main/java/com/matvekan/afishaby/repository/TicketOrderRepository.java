package com.matvekan.afishaby.repository;

import com.matvekan.afishaby.domain.order.TicketOrder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface TicketOrderRepository extends JpaRepository<TicketOrder, UUID> {
    Page<TicketOrder> findAllByUser_Id(UUID userId, Pageable pageable);

    Optional<TicketOrder> findByIdAndUser_Id(UUID orderId, UUID userId);
}
