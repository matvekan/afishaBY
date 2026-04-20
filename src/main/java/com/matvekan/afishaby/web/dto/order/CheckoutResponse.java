package com.matvekan.afishaby.web.dto.order;

import java.math.BigDecimal;
import java.util.UUID;

public record CheckoutResponse(
    UUID orderId,
    UUID paymentId,
    String externalRef,
    BigDecimal amount,
    String currency,
    String status,
    String webhookEndpoint
) {
}
