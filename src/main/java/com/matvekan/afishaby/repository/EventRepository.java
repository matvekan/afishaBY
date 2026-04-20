package com.matvekan.afishaby.repository;

import com.matvekan.afishaby.domain.event.Event;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface EventRepository extends JpaRepository<Event, UUID> {
    Page<Event> findAllByOrganizer_Id(UUID organizerId, Pageable pageable);

    Optional<Event> findByIdAndOrganizer_Id(UUID id, UUID organizerId);
}
