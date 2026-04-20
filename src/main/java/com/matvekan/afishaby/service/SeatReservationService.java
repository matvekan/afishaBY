package com.matvekan.afishaby.service;

import com.matvekan.afishaby.common.error.ConflictException;
import com.matvekan.afishaby.common.error.NotFoundException;
import com.matvekan.afishaby.domain.event.EventSession;
import com.matvekan.afishaby.domain.event.LockStatus;
import com.matvekan.afishaby.domain.event.Seat;
import com.matvekan.afishaby.domain.event.SeatLock;
import com.matvekan.afishaby.domain.user.User;
import com.matvekan.afishaby.repository.EventSessionRepository;
import com.matvekan.afishaby.repository.SeatLockRepository;
import com.matvekan.afishaby.repository.SeatRepository;
import com.matvekan.afishaby.repository.UserRepository;
import com.matvekan.afishaby.web.dto.SeatLockResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SeatReservationService {

    private static final int DEFAULT_LOCK_MINUTES = 15;

    private final SeatLockRepository seatLockRepository;
    private final EventSessionRepository eventSessionRepository;
    private final SeatRepository seatRepository;
    private final UserRepository userRepository;

    @Transactional
    public SeatLockResponse lockSeat(UUID sessionId, UUID seatId, String userEmail) {
        EventSession session = eventSessionRepository.findById(sessionId)
            .orElseThrow(() -> new NotFoundException("Session not found: " + sessionId));

        Seat seat = seatRepository.findById(seatId)
            .orElseThrow(() -> new NotFoundException("Seat not found: " + seatId));

        User user = userRepository.findByEmail(userEmail)
            .orElseThrow(() -> new NotFoundException("User not found: " + userEmail));

        UUID userId = user.getId();

        if (!seat.getHall().getId().equals(session.getHall().getId())) {
            throw new ConflictException("Seat does not belong to session hall");
        }

        LocalDateTime now = LocalDateTime.now();
        SeatLock seatLock = seatLockRepository.findForUpdate(sessionId, seatId)
            .map(existing -> reuseOrReject(existing, userId, now))
            .orElseGet(SeatLock::new);

        seatLock.setSession(session);
        seatLock.setSeat(seat);
        seatLock.setUser(user);
        seatLock.setStatus(LockStatus.ACTIVE);
        seatLock.setLockedUntil(now.plusMinutes(DEFAULT_LOCK_MINUTES));

        SeatLock savedLock = seatLockRepository.save(seatLock);
        return new SeatLockResponse(
            savedLock.getId(),
            savedLock.getSession().getId(),
            savedLock.getSeat().getId(),
            savedLock.getUser().getId(),
            savedLock.getLockedUntil()
        );
    }

    private SeatLock reuseOrReject(SeatLock existingLock, UUID userId, LocalDateTime now) {
        boolean isLockedByAnotherUser = !existingLock.getUser().getId().equals(userId);
        if (existingLock.isActiveAt(now) && isLockedByAnotherUser) {
            throw new ConflictException("Seat is already locked by another user");
        }

        if (!existingLock.isActiveAt(now)) {
            existingLock.setStatus(LockStatus.EXPIRED);
        }

        return existingLock;
    }
}
