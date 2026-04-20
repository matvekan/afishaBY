package com.matvekan.afishaby.service;

import com.matvekan.afishaby.common.api.PagedResult;
import com.matvekan.afishaby.common.error.ConflictException;
import com.matvekan.afishaby.common.error.NotFoundException;
import com.matvekan.afishaby.domain.event.Event;
import com.matvekan.afishaby.domain.event.EventSession;
import com.matvekan.afishaby.domain.event.EventStatus;
import com.matvekan.afishaby.domain.event.Hall;
import com.matvekan.afishaby.domain.user.User;
import com.matvekan.afishaby.repository.EventRepository;
import com.matvekan.afishaby.repository.EventSessionRepository;
import com.matvekan.afishaby.repository.HallRepository;
import com.matvekan.afishaby.repository.UserRepository;
import com.matvekan.afishaby.web.dto.organizer.OrganizerEventRequest;
import com.matvekan.afishaby.web.dto.organizer.OrganizerEventResponse;
import com.matvekan.afishaby.web.dto.organizer.OrganizerSessionRequest;
import com.matvekan.afishaby.web.dto.organizer.OrganizerSessionResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrganizerManagementService {

    private final UserRepository userRepository;
    private final EventRepository eventRepository;
    private final EventSessionRepository eventSessionRepository;
    private final HallRepository hallRepository;

    @Transactional(readOnly = true)
    public PagedResult<OrganizerEventResponse> findOrganizerEvents(String actorEmail, int page, int size) {
        User actor = getUser(actorEmail);
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());

        Page<Event> events = isAdmin(actor)
            ? eventRepository.findAll(pageable)
            : eventRepository.findAllByOrganizer_Id(actor.getId(), pageable);

        return new PagedResult<>(
            events.stream().map(this::toEventResponse).toList(),
            page,
            size,
            events.getTotalElements(),
            events.getTotalPages()
        );
    }

    @Transactional(readOnly = true)
    public OrganizerEventResponse findEvent(String actorEmail, UUID eventId) {
        User actor = getUser(actorEmail);
        Event event = getManageableEvent(actor, eventId);
        return toEventResponse(event);
    }

    @Transactional
    public OrganizerEventResponse createEvent(String actorEmail, OrganizerEventRequest request) {
        User actor = getUser(actorEmail);
        validateSalesWindow(request.startsSaleAt(), request.endsSaleAt());

        Event event = new Event();
        event.setOrganizer(actor);
        event.setTitle(request.title().trim());
        event.setDescription(request.description());
        event.setCategory(request.category().trim());
        event.setStatus(EventStatus.DRAFT);
        event.setStartsSaleAt(request.startsSaleAt());
        event.setEndsSaleAt(request.endsSaleAt());

        return toEventResponse(eventRepository.save(event));
    }

    @Transactional
    public OrganizerEventResponse updateEvent(String actorEmail, UUID eventId, OrganizerEventRequest request) {
        User actor = getUser(actorEmail);
        Event event = getManageableEvent(actor, eventId);
        validateSalesWindow(request.startsSaleAt(), request.endsSaleAt());

        event.setTitle(request.title().trim());
        event.setDescription(request.description());
        event.setCategory(request.category().trim());
        event.setStartsSaleAt(request.startsSaleAt());
        event.setEndsSaleAt(request.endsSaleAt());

        return toEventResponse(eventRepository.save(event));
    }

    @Transactional
    public OrganizerEventResponse updateEventStatus(String actorEmail, UUID eventId, EventStatus status) {
        User actor = getUser(actorEmail);
        Event event = getManageableEvent(actor, eventId);
        event.setStatus(status);
        return toEventResponse(eventRepository.save(event));
    }

    @Transactional
    public void deleteEvent(String actorEmail, UUID eventId) {
        User actor = getUser(actorEmail);
        Event event = getManageableEvent(actor, eventId);
        eventSessionRepository.deleteByEvent_Id(event.getId());
        eventRepository.delete(event);
    }

    @Transactional(readOnly = true)
    public PagedResult<OrganizerSessionResponse> findEventSessions(String actorEmail, UUID eventId, int page, int size) {
        User actor = getUser(actorEmail);
        Event event = getManageableEvent(actor, eventId);
        Pageable pageable = PageRequest.of(page, size, Sort.by("startsAt").ascending());

        Page<EventSession> sessions = eventSessionRepository.findAllByEvent_Id(event.getId(), pageable);

        return new PagedResult<>(
            sessions.stream().map(this::toSessionResponse).toList(),
            page,
            size,
            sessions.getTotalElements(),
            sessions.getTotalPages()
        );
    }

    @Transactional
    public OrganizerSessionResponse createSession(String actorEmail, UUID eventId, OrganizerSessionRequest request) {
        User actor = getUser(actorEmail);
        Event event = getManageableEvent(actor, eventId);
        validateSessionWindow(request.startsAt(), request.endsAt());

        Hall hall = hallRepository.findById(request.hallId())
            .orElseThrow(() -> new NotFoundException("Hall not found: " + request.hallId()));

        EventSession session = new EventSession();
        session.setEvent(event);
        session.setHall(hall);
        session.setStartsAt(request.startsAt());
        session.setEndsAt(request.endsAt());
        session.setBasePrice(request.basePrice());
        session.setCurrency(request.currency().toUpperCase());

        return toSessionResponse(eventSessionRepository.save(session));
    }

    @Transactional
    public OrganizerSessionResponse updateSession(String actorEmail, UUID eventId, UUID sessionId, OrganizerSessionRequest request) {
        User actor = getUser(actorEmail);
        getManageableEvent(actor, eventId);
        validateSessionWindow(request.startsAt(), request.endsAt());

        EventSession session = eventSessionRepository.findByIdAndEvent_Id(sessionId, eventId)
            .orElseThrow(() -> new NotFoundException("Session not found: " + sessionId));

        Hall hall = hallRepository.findById(request.hallId())
            .orElseThrow(() -> new NotFoundException("Hall not found: " + request.hallId()));

        session.setHall(hall);
        session.setStartsAt(request.startsAt());
        session.setEndsAt(request.endsAt());
        session.setBasePrice(request.basePrice());
        session.setCurrency(request.currency().toUpperCase());

        return toSessionResponse(eventSessionRepository.save(session));
    }

    @Transactional
    public OrganizerSessionResponse updateSessionStatus(String actorEmail, UUID eventId, UUID sessionId,
                                                        com.matvekan.afishaby.domain.event.SessionStatus status) {
        User actor = getUser(actorEmail);
        getManageableEvent(actor, eventId);

        EventSession session = eventSessionRepository.findByIdAndEvent_Id(sessionId, eventId)
            .orElseThrow(() -> new NotFoundException("Session not found: " + sessionId));
        session.setStatus(status);
        return toSessionResponse(eventSessionRepository.save(session));
    }

    @Transactional
    public void deleteSession(String actorEmail, UUID eventId, UUID sessionId) {
        User actor = getUser(actorEmail);
        getManageableEvent(actor, eventId);

        EventSession session = eventSessionRepository.findByIdAndEvent_Id(sessionId, eventId)
            .orElseThrow(() -> new NotFoundException("Session not found: " + sessionId));
        eventSessionRepository.delete(session);
    }

    private User getUser(String actorEmail) {
        return userRepository.findByEmail(actorEmail)
            .orElseThrow(() -> new NotFoundException("User not found: " + actorEmail));
    }

    private Event getManageableEvent(User actor, UUID eventId) {
        Event event = eventRepository.findById(eventId)
            .orElseThrow(() -> new NotFoundException("Event not found: " + eventId));

        if (!isAdmin(actor) && !event.getOrganizer().getId().equals(actor.getId())) {
            throw new AccessDeniedException("You cannot manage another organizer's event");
        }

        return event;
    }

    private boolean isAdmin(User actor) {
        return actor.hasRole("ROLE_ADMIN");
    }

    private void validateSalesWindow(LocalDateTime startsSaleAt, LocalDateTime endsSaleAt) {
        if (!startsSaleAt.isBefore(endsSaleAt)) {
            throw new ConflictException("Sales start date must be earlier than sales end date");
        }
    }

    private void validateSessionWindow(LocalDateTime startsAt, LocalDateTime endsAt) {
        if (!startsAt.isBefore(endsAt)) {
            throw new ConflictException("Session start date must be earlier than session end date");
        }
    }

    private OrganizerEventResponse toEventResponse(Event event) {
        return new OrganizerEventResponse(
            event.getId(),
            event.getTitle(),
            event.getDescription(),
            event.getCategory(),
            event.getStatus(),
            event.getStartsSaleAt(),
            event.getEndsSaleAt(),
            event.getCreatedAt()
        );
    }

    private OrganizerSessionResponse toSessionResponse(EventSession session) {
        return new OrganizerSessionResponse(
            session.getId(),
            session.getEvent().getId(),
            session.getHall().getId(),
            session.getHall().getName(),
            session.getStartsAt(),
            session.getEndsAt(),
            session.getBasePrice(),
            session.getCurrency(),
            session.getStatus()
        );
    }
}
