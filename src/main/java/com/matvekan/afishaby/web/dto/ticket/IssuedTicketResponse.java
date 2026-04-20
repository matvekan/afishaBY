package com.matvekan.afishaby.web.dto.ticket;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record IssuedTicketResponse(
    UUID ticketId,
    UUID orderId,
    UUID sessionId,
    String eventTitle,
    LocalDateTime startsAt,
    String venue,
    String hall,
    Integer rowNumber,
    Integer seatNumber,
    BigDecimal price,
    String currency,
    String qrCode
) {
}
