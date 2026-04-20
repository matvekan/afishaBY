package com.matvekan.afishaby.web.dto.payment;

import com.matvekan.afishaby.domain.order.PaymentStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record PaymentWebhookRequest(
    @NotBlank String externalRef,
    @NotNull PaymentStatus status
) {
}
