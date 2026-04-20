package com.matvekan.afishaby.service;

import com.matvekan.afishaby.common.api.PagedResult;
import com.matvekan.afishaby.common.error.ConflictException;
import com.matvekan.afishaby.common.error.NotFoundException;
import com.matvekan.afishaby.domain.event.EventSession;
import com.matvekan.afishaby.domain.event.LockStatus;
import com.matvekan.afishaby.domain.event.Seat;
import com.matvekan.afishaby.domain.event.SeatLock;
import com.matvekan.afishaby.domain.order.OrderStatus;
import com.matvekan.afishaby.domain.order.Payment;
import com.matvekan.afishaby.domain.order.PaymentStatus;
import com.matvekan.afishaby.domain.order.Ticket;
import com.matvekan.afishaby.domain.order.TicketOrder;
import com.matvekan.afishaby.domain.order.TicketStatus;
import com.matvekan.afishaby.domain.user.User;
import com.matvekan.afishaby.repository.EventSessionRepository;
import com.matvekan.afishaby.repository.PaymentRepository;
import com.matvekan.afishaby.repository.SeatLockRepository;
import com.matvekan.afishaby.repository.TicketOrderRepository;
import com.matvekan.afishaby.repository.TicketRepository;
import com.matvekan.afishaby.repository.UserRepository;
import com.matvekan.afishaby.web.dto.order.CheckoutResponse;
import com.matvekan.afishaby.web.dto.order.CreateCartOrderRequest;
import com.matvekan.afishaby.web.dto.order.OrderResponse;
import com.matvekan.afishaby.web.dto.order.OrderTicketResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderService {

    private static final Set<TicketStatus> BLOCKING_TICKET_STATUSES = Set.of(TicketStatus.RESERVED, TicketStatus.ISSUED);

    private final UserRepository userRepository;
    private final EventSessionRepository eventSessionRepository;
    private final SeatLockRepository seatLockRepository;
    private final TicketOrderRepository ticketOrderRepository;
    private final TicketRepository ticketRepository;
    private final PaymentRepository paymentRepository;

    @Transactional
    public OrderResponse createCartOrder(String userEmail, CreateCartOrderRequest request) {
        User user = getUser(userEmail);
        EventSession session = eventSessionRepository.findById(request.sessionId())
            .orElseThrow(() -> new NotFoundException("Session not found: " + request.sessionId()));

        if (request.seatIds().isEmpty()) {
            throw new ConflictException("At least one seat is required");
        }

        List<Ticket> reservedTickets = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();

        for (UUID seatId : request.seatIds()) {
            SeatLock lock = seatLockRepository.findForUpdate(session.getId(), seatId)
                .orElseThrow(() -> new ConflictException("Seat lock is missing for seat: " + seatId));

            if (!lock.isActiveAt(now) || lock.getStatus() != LockStatus.ACTIVE) {
                throw new ConflictException("Seat lock expired for seat: " + seatId);
            }
            if (!lock.getUser().getId().equals(user.getId())) {
                throw new AccessDeniedException("Seat lock does not belong to current user");
            }

            if (ticketRepository.existsBySession_IdAndSeat_IdAndStatusIn(session.getId(), seatId, BLOCKING_TICKET_STATUSES)) {
                throw new ConflictException("Seat already reserved or sold: " + seatId);
            }

            lock.setStatus(LockStatus.RELEASED);

            Ticket ticket = new Ticket();
            ticket.setSession(session);
            ticket.setSeat(lock.getSeat());
            ticket.setPrice(session.getBasePrice());
            ticket.setStatus(TicketStatus.RESERVED);
            ticket.setQrCode("pending-" + UUID.randomUUID());
            reservedTickets.add(ticket);
        }

        BigDecimal total = session.getBasePrice().multiply(BigDecimal.valueOf(reservedTickets.size()));

        TicketOrder order = new TicketOrder();
        order.setUser(user);
        order.setSession(session);
        order.setCurrency(session.getCurrency());
        order.setTotalAmount(total);
        order.setStatus(OrderStatus.CART);
        order = ticketOrderRepository.save(order);

        for (Ticket ticket : reservedTickets) {
            ticket.setOrder(order);
        }
        ticketRepository.saveAll(reservedTickets);

        return toOrderResponse(order, reservedTickets);
    }

    @Transactional
    public CheckoutResponse checkoutOrder(String userEmail, UUID orderId) {
        User user = getUser(userEmail);
        TicketOrder order = getManageableOrder(user, orderId);

        if (order.getStatus() != OrderStatus.CART) {
            throw new ConflictException("Order is not in cart state");
        }

        if (ticketRepository.findAllByOrder_Id(order.getId()).isEmpty()) {
            throw new ConflictException("Cannot checkout empty order");
        }

        order.setStatus(OrderStatus.PENDING_PAYMENT);

        Payment payment = new Payment();
        payment.setOrder(order);
        payment.setAmount(order.getTotalAmount());
        payment.setCurrency(order.getCurrency());
        payment.setStatus(PaymentStatus.PENDING);
        payment.setExternalRef("PAY-" + UUID.randomUUID());
        payment = paymentRepository.save(payment);

        return new CheckoutResponse(
            order.getId(),
            payment.getId(),
            payment.getExternalRef(),
            payment.getAmount(),
            payment.getCurrency(),
            payment.getStatus().name(),
            "/api/v1/payments/webhook"
        );
    }

    @Transactional(readOnly = true)
    public PagedResult<OrderResponse> findMyOrders(String userEmail, int page, int size) {
        User user = getUser(userEmail);
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<TicketOrder> orders = ticketOrderRepository.findAllByUser_Id(user.getId(), pageable);

        List<OrderResponse> items = orders.stream()
            .map(order -> toOrderResponse(order, ticketRepository.findAllByOrder_Id(order.getId())))
            .toList();

        return new PagedResult<>(items, page, size, orders.getTotalElements(), orders.getTotalPages());
    }

    @Transactional(readOnly = true)
    public OrderResponse findMyOrder(String userEmail, UUID orderId) {
        User user = getUser(userEmail);
        TicketOrder order = getManageableOrder(user, orderId);
        return toOrderResponse(order, ticketRepository.findAllByOrder_Id(order.getId()));
    }

    @Transactional(readOnly = true)
    public TicketOrder getOrderById(UUID orderId) {
        return ticketOrderRepository.findById(orderId)
            .orElseThrow(() -> new NotFoundException("Order not found: " + orderId));
    }

    @Transactional
    public void markOrderPaid(TicketOrder order) {
        order.setStatus(OrderStatus.PAID);

        List<Ticket> tickets = ticketRepository.findAllByOrder_Id(order.getId());
        for (Ticket ticket : tickets) {
            ticket.setStatus(TicketStatus.ISSUED);
            ticket.setQrCode(buildQr(ticket));
            ticket.setIssuedAt(LocalDateTime.now());
        }
    }

    @Transactional
    public void markOrderCancelled(TicketOrder order) {
        order.setStatus(OrderStatus.CANCELLED);

        List<Ticket> tickets = ticketRepository.findAllByOrder_Id(order.getId());
        for (Ticket ticket : tickets) {
            ticket.setStatus(TicketStatus.CANCELLED);
        }
    }

    private String buildQr(Ticket ticket) {
        return "AFISHA|" + ticket.getId() + "|" + ticket.getSession().getId() + "|" + UUID.randomUUID();
    }

    private User getUser(String userEmail) {
        return userRepository.findByEmail(userEmail)
            .orElseThrow(() -> new NotFoundException("User not found: " + userEmail));
    }

    private TicketOrder getManageableOrder(User user, UUID orderId) {
        if (user.hasRole("ROLE_ADMIN")) {
            return ticketOrderRepository.findById(orderId)
                .orElseThrow(() -> new NotFoundException("Order not found: " + orderId));
        }

        return ticketOrderRepository.findByIdAndUser_Id(orderId, user.getId())
            .orElseThrow(() -> new NotFoundException("Order not found: " + orderId));
    }

    private OrderResponse toOrderResponse(TicketOrder order, List<Ticket> tickets) {
        List<OrderTicketResponse> mappedTickets = tickets.stream()
            .map(ticket -> new OrderTicketResponse(
                ticket.getId(),
                ticket.getSeat().getId(),
                ticket.getSeat().getRowNumber(),
                ticket.getSeat().getSeatNumber(),
                ticket.getPrice(),
                ticket.getStatus().name(),
                ticket.getStatus() == TicketStatus.ISSUED ? ticket.getQrCode() : null
            ))
            .toList();

        return new OrderResponse(
            order.getId(),
            order.getSession().getId(),
            order.getTotalAmount(),
            order.getCurrency(),
            order.getStatus().name(),
            order.getCreatedAt(),
            mappedTickets
        );
    }
}
