package com.matvekan.afishaby.repository;

import com.matvekan.afishaby.domain.event.SeatLock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;
import java.util.Optional;
import java.util.UUID;

public interface SeatLockRepository extends JpaRepository<SeatLock, UUID> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        select l from SeatLock l
        where l.session.id = :sessionId and l.seat.id = :seatId
    """)
    Optional<SeatLock> findForUpdate(@Param("sessionId") UUID sessionId, @Param("seatId") UUID seatId);
}
