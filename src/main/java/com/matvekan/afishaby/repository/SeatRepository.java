package com.matvekan.afishaby.repository;

import com.matvekan.afishaby.domain.event.Seat;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface SeatRepository extends JpaRepository<Seat, UUID> {
}
