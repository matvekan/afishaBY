package com.matvekan.afishaby.service;

import com.matvekan.afishaby.common.error.ConflictException;
import com.matvekan.afishaby.common.error.NotFoundException;
import com.matvekan.afishaby.domain.order.OrderStatus;
import com.matvekan.afishaby.domain.order.Payment;
import com.matvekan.afishaby.domain.order.PaymentStatus;
import com.matvekan.afishaby.domain.order.TicketOrder;
import com.matvekan.afishaby.repository.PaymentRepository;
import com.matvekan.afishaby.web.dto.payment.PaymentWebhookRequest;
import com.matvekan.afishaby.web.dto.payment.PaymentWebhookResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderService orderService;

    @Transactional
    public PaymentWebhookResponse processWebhook(PaymentWebhookRequest request) {
        Payment payment = paymentRepository.findByExternalRef(request.externalRef())
            .orElseThrow(() -> new NotFoundException("Payment not found by externalRef: " + request.externalRef()));

        if (payment.getStatus() == PaymentStatus.SUCCEEDED || payment.getStatus() == PaymentStatus.FAILED) {
            return new PaymentWebhookResponse(
                payment.getId(),
                payment.getOrder().getId(),
                payment.getStatus().name(),
                payment.getOrder().getStatus().name()
            );
        }

        if (request.status() == PaymentStatus.PENDING) {
            throw new ConflictException("Webhook status PENDING is not allowed for finalization");
        }

        payment.setStatus(request.status());

        TicketOrder order = orderService.getOrderById(payment.getOrder().getId());
        if (order.getStatus() != OrderStatus.PENDING_PAYMENT) {
            throw new ConflictException("Order is not awaiting payment");
        }

        if (request.status() == PaymentStatus.SUCCEEDED) {
            orderService.markOrderPaid(order);
        } else {
            orderService.markOrderCancelled(order);
        }

        return new PaymentWebhookResponse(
            payment.getId(),
            order.getId(),
            payment.getStatus().name(),
            order.getStatus().name()
        );
    }
}
