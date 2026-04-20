package com.matvekan.afishaby.web.dto.order;

import java.math.BigDecimal;
import java.util.UUID;

public record OrderTicketResponse(
    UUID ticketId,
    UUID seatId,
    Integer rowNumber,
    Integer seatNumber,
    BigDecimal price,
    String status,
    String qrCode
) {
}
