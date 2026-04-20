package com.matvekan.afishaby;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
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

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CheckoutPaymentFlowTest {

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
    private SeatRepository seatRepository;
    @Autowired
    private EventRepository eventRepository;
    @Autowired
    private EventSessionRepository eventSessionRepository;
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

    private UUID sessionId;
    private UUID seatId;

    @BeforeEach
    void setup() {
        refreshTokenRepository.deleteAll();
        paymentRepository.deleteAll();
        ticketRepository.deleteAll();
        ticketOrderRepository.deleteAll();
        seatLockRepository.deleteAll();
        eventSessionRepository.deleteAll();
        eventRepository.deleteAll();
        seatRepository.deleteAll();
        hallRepository.deleteAll();
        venueRepository.deleteAll();
        userRepository.deleteAll();
        roleRepository.deleteAll();

        Role organizerRole = roleRepository.save(new Role(null, "ROLE_ORGANIZER"));
        Role userRole = roleRepository.save(new Role(null, "ROLE_USER"));
        roleRepository.save(new Role(null, "ROLE_ADMIN"));

        User organizer = new User();
        organizer.setEmail("org2@test.com");
        organizer.setPasswordHash(passwordEncoder.encode("organizer123"));
        organizer.setFirstName("Org");
        organizer.setLastName("Owner");
        organizer.setStatus(UserStatus.ACTIVE);
        organizer.addRole(organizerRole);
        organizer = userRepository.save(organizer);

        User buyer = new User();
        buyer.setEmail("buyer@test.com");
        buyer.setPasswordHash(passwordEncoder.encode("buyer12345"));
        buyer.setFirstName("Buyer");
        buyer.setLastName("User");
        buyer.setStatus(UserStatus.ACTIVE);
        buyer.addRole(userRole);
        userRepository.save(buyer);

        Venue venue = new Venue();
        venue.setName("Venue 2");
        venue.setCity("Minsk");
        venue.setAddress("Street 2");
        venue = venueRepository.save(venue);

        Hall hall = new Hall();
        hall.setVenue(venue);
        hall.setName("Hall 2");
        hall.setRowsCount(3);
        hall.setSeatsPerRow(3);
        hall = hallRepository.save(hall);

        Seat seat = new Seat();
        seat.setHall(hall);
        seat.setRowNumber(1);
        seat.setSeatNumber(1);
        seat.setZoneLabel("VIP");
        seat = seatRepository.save(seat);
        seatId = seat.getId();

        Event event = new Event();
        event.setOrganizer(organizer);
        event.setTitle("Checkout Flow Event");
        event.setDescription("Test event");
        event.setCategory("Music");
        event.setStatus(EventStatus.PUBLISHED);
        event.setStartsSaleAt(LocalDateTime.now().minusDays(1));
        event.setEndsSaleAt(LocalDateTime.now().plusDays(20));
        event = eventRepository.save(event);

        EventSession session = new EventSession();
        session.setEvent(event);
        session.setHall(hall);
        session.setStartsAt(LocalDateTime.now().plusDays(10));
        session.setEndsAt(LocalDateTime.now().plusDays(10).plusHours(2));
        session.setBasePrice(new BigDecimal("80.00"));
        session.setCurrency("BYN");
        session.setStatus(SessionStatus.SCHEDULED);
        session = eventSessionRepository.save(session);
        sessionId = session.getId();
    }

    @Test
    void fullCheckoutAndPaymentWebhookFlowWorks() throws Exception {
        String token = loginAndGetAccessToken("buyer@test.com", "buyer12345");

        String lockBody = """
            {
              "seatId": "%s"
            }
            """.formatted(seatId);

        mockMvc.perform(post("/api/v1/sessions/{sessionId}/locks", sessionId)
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(lockBody))
            .andExpect(status().isOk());

        String cartBody = """
            {
              "sessionId": "%s",
              "seatIds": ["%s"]
            }
            """.formatted(sessionId, seatId);

        String cartResponse = mockMvc.perform(post("/api/v1/orders/cart")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(cartBody))
            .andExpect(status().isOk())
            .andReturn()
            .getResponse()
            .getContentAsString();

        String orderId = objectMapper.readTree(cartResponse).path("data").path("orderId").asText();
        assertThat(orderId).isNotBlank();

        String checkoutResponse = mockMvc.perform(post("/api/v1/orders/{orderId}/checkout", orderId)
                .header("Authorization", "Bearer " + token))
            .andExpect(status().isOk())
            .andReturn()
            .getResponse()
            .getContentAsString();

        String externalRef = objectMapper.readTree(checkoutResponse).path("data").path("externalRef").asText();
        assertThat(externalRef).startsWith("PAY-");

        String webhookBody = """
            {
              "externalRef": "%s",
              "status": "SUCCEEDED"
            }
            """.formatted(externalRef);

        mockMvc.perform(post("/api/v1/payments/webhook")
                .contentType(MediaType.APPLICATION_JSON)
                .content(webhookBody))
            .andExpect(status().isOk());

        String ticketsResponse = mockMvc.perform(get("/api/v1/tickets/my")
                .header("Authorization", "Bearer " + token))
            .andExpect(status().isOk())
            .andReturn()
            .getResponse()
            .getContentAsString();

        JsonNode ticket = objectMapper.readTree(ticketsResponse).path("data").get(0);
        assertThat(ticket.path("qrCode").asText()).startsWith("AFISHA|");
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
