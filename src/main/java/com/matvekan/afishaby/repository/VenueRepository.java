package com.matvekan.afishaby.repository;

import com.matvekan.afishaby.domain.event.Venue;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface VenueRepository extends JpaRepository<Venue, UUID> {
}
