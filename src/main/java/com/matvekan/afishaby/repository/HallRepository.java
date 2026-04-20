package com.matvekan.afishaby.repository;

import com.matvekan.afishaby.domain.event.Hall;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface HallRepository extends JpaRepository<Hall, UUID> {
}
