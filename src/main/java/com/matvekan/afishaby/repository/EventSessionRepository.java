package com.matvekan.afishaby.repository;

import com.matvekan.afishaby.domain.event.EventSession;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;

import java.util.Optional;
import java.util.UUID;

public interface EventSessionRepository extends JpaRepository<EventSession, UUID>, JpaSpecificationExecutor<EventSession> {

    Page<EventSession> findAllByEvent_Id(UUID eventId, Pageable pageable);

    Optional<EventSession> findByIdAndEvent_Id(UUID sessionId, UUID eventId);

    @Modifying
    long deleteByEvent_Id(UUID eventId);
}
