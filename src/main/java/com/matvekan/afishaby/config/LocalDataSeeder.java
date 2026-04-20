package com.matvekan.afishaby.config;

import com.matvekan.afishaby.domain.event.Event;
import com.matvekan.afishaby.domain.event.EventSession;
import com.matvekan.afishaby.domain.event.EventStatus;
import com.matvekan.afishaby.domain.event.Hall;
import com.matvekan.afishaby.domain.event.Seat;
import com.matvekan.afishaby.domain.event.SessionStatus;
import com.matvekan.afishaby.domain.event.Venue;
import com.matvekan.afishaby.domain.user.Role;
import com.matvekan.afishaby.domain.user.User;
import com.matvekan.afishaby.domain.user.UserStatus;
import com.matvekan.afishaby.repository.EventRepository;
import com.matvekan.afishaby.repository.EventSessionRepository;
import com.matvekan.afishaby.repository.HallRepository;
import com.matvekan.afishaby.repository.RoleRepository;
import com.matvekan.afishaby.repository.SeatRepository;
import com.matvekan.afishaby.repository.UserRepository;
import com.matvekan.afishaby.repository.VenueRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Component
@Profile("local")
@RequiredArgsConstructor
public class LocalDataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final VenueRepository venueRepository;
    private final HallRepository hallRepository;
    private final SeatRepository seatRepository;
    private final EventRepository eventRepository;
    private final EventSessionRepository eventSessionRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        Role adminRole = roleRepository.findByName("ROLE_ADMIN")
            .orElseGet(() -> roleRepository.save(new Role(null, "ROLE_ADMIN")));
        Role organizerRole = roleRepository.findByName("ROLE_ORGANIZER")
            .orElseGet(() -> roleRepository.save(new Role(null, "ROLE_ORGANIZER")));
        Role userRole = roleRepository.findByName("ROLE_USER")
            .orElseGet(() -> roleRepository.save(new Role(null, "ROLE_USER")));

        if (userRepository.findByEmail("admin@afisha.by").isEmpty()) {
            User admin = new User();
            admin.setEmail("admin@afisha.by");
            admin.setPasswordHash(passwordEncoder.encode("admin123"));
            admin.setFirstName("System");
            admin.setLastName("Admin");
            admin.setStatus(UserStatus.ACTIVE);
            admin.addRole(adminRole);
            userRepository.save(admin);
        }

        User organizer = userRepository.findByEmail("organizer@afisha.by")
            .orElseGet(() -> {
                User newOrganizer = new User();
                newOrganizer.setEmail("organizer@afisha.by");
                newOrganizer.setPasswordHash(passwordEncoder.encode("organizer123"));
                newOrganizer.setFirstName("Event");
                newOrganizer.setLastName("Owner");
                newOrganizer.setStatus(UserStatus.ACTIVE);
                newOrganizer.addRole(organizerRole);
                return userRepository.save(newOrganizer);
            });

        if (userRepository.findByEmail("user@afisha.by").isEmpty()) {
            User user = new User();
            user.setEmail("user@afisha.by");
            user.setPasswordHash(passwordEncoder.encode("user123"));
            user.setFirstName("Demo");
            user.setLastName("User");
            user.setStatus(UserStatus.ACTIVE);
            user.addRole(userRole);
            userRepository.save(user);
        }

        if (eventSessionRepository.count() > 0) {
            return;
        }

        Venue venue = new Venue();
        venue.setName("Minsk Arena");
        venue.setCity("Minsk");
        venue.setAddress("Pobediteley Ave 111");
        venue = venueRepository.save(venue);

        Hall hall = new Hall();
        hall.setVenue(venue);
        hall.setName("Main Hall");
        hall.setRowsCount(3);
        hall.setSeatsPerRow(4);
        hall = hallRepository.save(hall);

        for (int row = 1; row <= hall.getRowsCount(); row++) {
            for (int seatNumber = 1; seatNumber <= hall.getSeatsPerRow(); seatNumber++) {
                Seat seat = new Seat();
                seat.setHall(hall);
                seat.setRowNumber(row);
                seat.setSeatNumber(seatNumber);
                seat.setZoneLabel(row == 1 ? "VIP" : "STANDARD");
                seatRepository.save(seat);
            }
        }

        Event event = new Event();
        event.setOrganizer(organizer);
        event.setTitle("Spring Java Meetup");
        event.setDescription("Demo event for developing the ticketing workflow");
        event.setCategory("IT");
        event.setStatus(EventStatus.PUBLISHED);
        event.setStartsSaleAt(LocalDateTime.now().minusDays(3));
        event.setEndsSaleAt(LocalDateTime.now().plusDays(10));
        event = eventRepository.save(event);

        EventSession session = new EventSession();
        session.setEvent(event);
        session.setHall(hall);
        session.setStartsAt(LocalDateTime.now().plusDays(5));
        session.setEndsAt(LocalDateTime.now().plusDays(5).plusHours(2));
        session.setBasePrice(new BigDecimal("49.99"));
        session.setCurrency("BYN");
        session.setStatus(SessionStatus.SCHEDULED);
        eventSessionRepository.save(session);
    }
}
