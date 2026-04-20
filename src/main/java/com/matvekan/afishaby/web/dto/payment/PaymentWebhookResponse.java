package com.matvekan.afishaby.web.dto.payment;

import java.util.UUID;

public record PaymentWebhookResponse(
    UUID paymentId,
    UUID orderId,
    String paymentStatus,
    String orderStatus
) {
}
