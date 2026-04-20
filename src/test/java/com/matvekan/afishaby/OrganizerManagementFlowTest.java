package com.matvekan.afishaby;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.matvekan.afishaby.domain.event.Hall;
import com.matvekan.afishaby.domain.event.Venue;
import com.matvekan.afishaby.domain.user.Role;
import com.matvekan.afishaby.domain.user.User;
import com.matvekan.afishaby.domain.user.UserStatus;
import com.matvekan.afishaby.repository.EventRepository;
import com.matvekan.afishaby.repository.EventSessionRepository;
import com.matvekan.afishaby.repository.HallRepository;
import com.matvekan.afishaby.repository.PaymentRepository;
import com.matvekan.afishaby.repository.RefreshTokenRepository;
import com.matvekan.afishaby.repository.RoleRepository;
import com.matvekan.afishaby.repository.SeatLockRepository;
import com.matvekan.afishaby.repository.SeatRepository;
import com.matvekan.afishaby.repository.TicketOrderRepository;
import com.matvekan.afishaby.repository.TicketRepository;
import com.matvekan.afishaby.repository.UserRepository;
import com.matvekan.afishaby.repository.VenueRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class OrganizerManagementFlowTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private RoleRepository roleRepository;
    @Autowired
    private VenueRepository venueRepository;
    @Autowired
    private HallRepository hallRepository;
    @Autowired
    private EventRepository eventRepository;
    @Autowired
    private EventSessionRepository eventSessionRepository;
    @Autowired
    private SeatRepository seatRepository;
    @Autowired
    private SeatLockRepository seatLockRepository;
    @Autowired
    private TicketRepository ticketRepository;
    @Autowired
    private TicketOrderRepository ticketOrderRepository;
    @Autowired
    private PaymentRepository paymentRepository;
    @Autowired
    private RefreshTokenRepository refreshTokenRepository;

    private UUID hallId;

    @BeforeEach
    void setup() {
        refreshTokenRepository.deleteAll();
        paymentRepository.deleteAll();
        ticketRepository.deleteAll();
        ticketOrderRepository.deleteAll();
        seatLockRepository.deleteAll();
        seatRepository.deleteAll();
        eventSessionRepository.deleteAll();
        eventRepository.deleteAll();
        hallRepository.deleteAll();
        venueRepository.deleteAll();
        userRepository.deleteAll();
        roleRepository.deleteAll();

        Role organizerRole = roleRepository.save(new Role(null, "ROLE_ORGANIZER"));
        roleRepository.save(new Role(null, "ROLE_USER"));
        roleRepository.save(new Role(null, "ROLE_ADMIN"));

        User organizer = new User();
        organizer.setEmail("organizer@test.com");
        organizer.setPasswordHash(passwordEncoder.encode("organizer123"));
        organizer.setFirstName("Org");
        organizer.setLastName("User");
        organizer.setStatus(UserStatus.ACTIVE);
        organizer.addRole(organizerRole);
        userRepository.save(organizer);

        Venue venue = new Venue();
        venue.setName("Test Venue");
        venue.setCity("Minsk");
        venue.setAddress("Test street 1");
        venue = venueRepository.save(venue);

        Hall hall = new Hall();
        hall.setVenue(venue);
        hall.setName("A Hall");
        hall.setRowsCount(10);
        hall.setSeatsPerRow(20);
        hall = hallRepository.save(hall);

        hallId = hall.getId();
    }

    @Test
    void organizerCanManageEventsAndSessions() throws Exception {
        String accessToken = loginAndGetAccessToken("organizer@test.com", "organizer123");

        String createEventJson = """
            {
              "title": "Rock Night",
              "description": "Evening show",
              "category": "Music",
              "startsSaleAt": "%s",
              "endsSaleAt": "%s"
            }
            """.formatted(LocalDateTime.now().plusDays(1), LocalDateTime.now().plusDays(10));

        String createEventResponse = mockMvc.perform(post("/api/v1/organizer/events")
                .header("Authorization", "Bearer " + accessToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(createEventJson))
            .andExpect(status().isOk())
            .andReturn()
            .getResponse()
            .getContentAsString();

        JsonNode createdEvent = objectMapper.readTree(createEventResponse);
        String eventId = createdEvent.path("data").path("id").asText();
        assertThat(eventId).isNotBlank();

        mockMvc.perform(get("/api/v1/organizer/events")
                .header("Authorization", "Bearer " + accessToken))
            .andExpect(status().isOk());

        String createSessionJson = """
            {
              "hallId": "%s",
              "startsAt": "%s",
              "endsAt": "%s",
              "basePrice": 120.50,
              "currency": "BYN"
            }
            """.formatted(hallId, LocalDateTime.now().plusDays(15), LocalDateTime.now().plusDays(15).plusHours(2));

        String createSessionResponse = mockMvc.perform(post("/api/v1/organizer/events/{eventId}/sessions", eventId)
                .header("Authorization", "Bearer " + accessToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(createSessionJson))
            .andExpect(status().isOk())
            .andReturn()
            .getResponse()
            .getContentAsString();

        JsonNode createdSession = objectMapper.readTree(createSessionResponse);
        String sessionId = createdSession.path("data").path("id").asText();
        assertThat(sessionId).isNotBlank();

        mockMvc.perform(patch("/api/v1/organizer/events/{eventId}/status", eventId)
                .header("Authorization", "Bearer " + accessToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"status\":\"PUBLISHED\"}"))
            .andExpect(status().isOk());

        mockMvc.perform(patch("/api/v1/organizer/events/{eventId}/sessions/{sessionId}/status", eventId, sessionId)
                .header("Authorization", "Bearer " + accessToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"status\":\"SCHEDULED\"}"))
            .andExpect(status().isOk());

        String updateSessionJson = """
            {
              "hallId": "%s",
              "startsAt": "%s",
              "endsAt": "%s",
              "basePrice": 99.99,
              "currency": "usd"
            }
            """.formatted(hallId, LocalDateTime.now().plusDays(16), LocalDateTime.now().plusDays(16).plusHours(2));

        mockMvc.perform(put("/api/v1/organizer/events/{eventId}/sessions/{sessionId}", eventId, sessionId)
                .header("Authorization", "Bearer " + accessToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(updateSessionJson))
            .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/organizer/events/{eventId}/sessions", eventId)
                .header("Authorization", "Bearer " + accessToken))
            .andExpect(status().isOk());
    }

    private String loginAndGetAccessToken(String email, String password) throws Exception {
        String loginJson = """
            {
              "email": "%s",
              "password": "%s"
            }
            """.formatted(email, password);

        String response = mockMvc.perform(post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(loginJson))
            .andExpect(status().isOk())
            .andReturn()
            .getResponse()
            .getContentAsString();

        return objectMapper.readTree(response).path("data").path("accessToken").asText();
    }
}
