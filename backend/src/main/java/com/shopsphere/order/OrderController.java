
package com.shopsphere.order;

import com.shopsphere.common.ApiResponse;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // Place a new order
    @PostMapping
    public ResponseEntity<ApiResponse<OrderResponse>> placeOrder(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody PlaceOrderRequest request) {

        OrderResponse response = orderService.placeOrder(
                userDetails.getUsername(), request);

        return ResponseEntity.status(HttpStatus.CREATED).body(
                ApiResponse.success(
                        "Order placed successfully", response));
    }

    // Get logged-in user's order history
    @GetMapping
    public ResponseEntity<ApiResponse<List<OrderResponse>>> getMyOrders(
            @AuthenticationPrincipal UserDetails userDetails) {

        List<OrderResponse> response =
                orderService.getMyOrders(userDetails.getUsername());

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Orders retrieved successfully", response));
    }

    // Get a specific order
    @GetMapping("/{orderNumber}")
    public ResponseEntity<ApiResponse<OrderResponse>> getOrderByNumber(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable String orderNumber) {

        OrderResponse response = orderService.getOrderByNumber(
                userDetails.getUsername(), orderNumber);

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Order retrieved successfully", response));
    }

    // Cancel an order
    @PutMapping("/{orderNumber}/cancel")
    public ResponseEntity<ApiResponse<OrderResponse>> cancelOrder(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable String orderNumber) {

        OrderResponse response = orderService.cancelOrder(
                userDetails.getUsername(), orderNumber);

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Order cancelled successfully", response));
    }
}
