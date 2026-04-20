package com.matvekan.afishaby.service;

import com.matvekan.afishaby.common.api.PagedResult;
import com.matvekan.afishaby.domain.event.EventSession;
import com.matvekan.afishaby.domain.event.SessionStatus;
import com.matvekan.afishaby.repository.EventSessionRepository;
import com.matvekan.afishaby.web.dto.EventSessionResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EventSessionService {

    private final EventSessionRepository eventSessionRepository;

    @Transactional(readOnly = true)
    public PagedResult<EventSessionResponse> findPublishedSessions(String city, LocalDate fromDate, LocalDate toDate, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("startsAt").ascending());

        LocalDateTime fromDateTime = fromDate == null ? null : fromDate.atStartOfDay();
        LocalDateTime toDateTime = toDate == null ? null : toDate.atTime(LocalTime.MAX);
        String normalizedCity = city == null || city.isBlank() ? null : city.trim().toLowerCase();

        Specification<EventSession> specification = Specification
            .where(hasStatus(SessionStatus.SCHEDULED))
            .and(hasCity(normalizedCity))
            .and(startsFrom(fromDateTime))
            .and(startsUntil(toDateTime));

        Page<EventSession> sessions = eventSessionRepository.findAll(specification, pageable);

        List<EventSessionResponse> items = sessions.stream()
            .map(this::toResponse)
            .toList();

        return new PagedResult<>(items, page, size, sessions.getTotalElements(), sessions.getTotalPages());
    }

    private EventSessionResponse toResponse(EventSession session) {
        return new EventSessionResponse(
            session.getId(),
            session.getEvent().getId(),
            session.getEvent().getTitle(),
            session.getEvent().getCategory(),
            session.getHall().getVenue().getCity(),
            session.getHall().getVenue().getName(),
            session.getHall().getName(),
            session.getStartsAt(),
            session.getEndsAt(),
            session.getBasePrice(),
            session.getCurrency()
        );
    }

    private Specification<EventSession> hasStatus(SessionStatus status) {
        return (root, query, cb) -> cb.equal(root.get("status"), status);
    }

    private Specification<EventSession> hasCity(String city) {
        if (city == null) {
            return null;
        }
        return (root, query, cb) -> cb.equal(cb.lower(root.get("hall").get("venue").get("city")), city);
    }

    private Specification<EventSession> startsFrom(LocalDateTime fromDate) {
        if (fromDate == null) {
            return null;
        }
        return (root, query, cb) -> cb.greaterThanOrEqualTo(root.get("startsAt"), fromDate);
    }

    private Specification<EventSession> startsUntil(LocalDateTime toDate) {
        if (toDate == null) {
            return null;
        }
        return (root, query, cb) -> cb.lessThanOrEqualTo(root.get("startsAt"), toDate);
    }
}
