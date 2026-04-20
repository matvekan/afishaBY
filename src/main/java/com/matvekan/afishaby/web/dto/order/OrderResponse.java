package com.matvekan.afishaby.web.dto.order;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record OrderResponse(
    UUID orderId,
    UUID sessionId,
    BigDecimal totalAmount,
    String currency,
    String status,
    LocalDateTime createdAt,
    List<OrderTicketResponse> tickets
) {
}
