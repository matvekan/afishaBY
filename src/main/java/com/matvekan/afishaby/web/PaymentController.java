package com.matvekan.afishaby.web;

import com.matvekan.afishaby.common.api.ApiResponse;
import com.matvekan.afishaby.service.PaymentService;
import com.matvekan.afishaby.web.dto.payment.PaymentWebhookRequest;
import com.matvekan.afishaby.web.dto.payment.PaymentWebhookResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/webhook")
    public ApiResponse<PaymentWebhookResponse> webhook(@Valid @RequestBody PaymentWebhookRequest request) {
        return ApiResponse.of("Webhook processed", paymentService.processWebhook(request));
    }
}
