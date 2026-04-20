package com.matvekan.afishaby.repository;

import com.matvekan.afishaby.domain.order.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface PaymentRepository extends JpaRepository<Payment, UUID> {
    Optional<Payment> findByExternalRef(String externalRef);

    Optional<Payment> findByOrder_Id(UUID orderId);
}
