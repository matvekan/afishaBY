package com.matvekan.afishaby.web;

import com.matvekan.afishaby.common.api.ApiResponse;
import com.matvekan.afishaby.common.api.PagedResult;
import com.matvekan.afishaby.service.OrderService;
import com.matvekan.afishaby.web.dto.order.CheckoutResponse;
import com.matvekan.afishaby.web.dto.order.CreateCartOrderRequest;
import com.matvekan.afishaby.web.dto.order.OrderResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('USER','ORGANIZER','ADMIN')")
public class OrderController {

    private final OrderService orderService;

    @PostMapping("/cart")
    public ApiResponse<OrderResponse> createCartOrder(Authentication authentication,
                                                      @Valid @RequestBody CreateCartOrderRequest request) {
        return ApiResponse.of("Cart order created", orderService.createCartOrder(authentication.getName(), request));
    }

    @GetMapping("/my")
    public ApiResponse<PagedResult<OrderResponse>> findMyOrders(Authentication authentication,
                                                                 @RequestParam(defaultValue = "0") int page,
                                                                 @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.of("Orders fetched", orderService.findMyOrders(authentication.getName(), page, size));
    }

    @GetMapping("/{orderId}")
    public ApiResponse<OrderResponse> findMyOrder(Authentication authentication, @PathVariable UUID orderId) {
        return ApiResponse.of("Order fetched", orderService.findMyOrder(authentication.getName(), orderId));
    }

    @PostMapping("/{orderId}/checkout")
    public ApiResponse<CheckoutResponse> checkout(Authentication authentication, @PathVariable UUID orderId) {
        return ApiResponse.of("Checkout created", orderService.checkoutOrder(authentication.getName(), orderId));
    }
}
