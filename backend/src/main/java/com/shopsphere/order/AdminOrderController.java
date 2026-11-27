
package com.shopsphere.order;

import com.shopsphere.common.ApiResponse;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/orders")
public class AdminOrderController {

    private final OrderService orderService;

    public AdminOrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // Get all orders
    @GetMapping
    public ResponseEntity<ApiResponse<List<OrderResponse>>> getAllOrders() {

        List<OrderResponse> response = orderService.getAllOrders();

        return ResponseEntity.ok(
                ApiResponse.success(
                        "All orders retrieved successfully",
                        response
                )
        );
    }

    // Get orders by status
    @GetMapping("/status/{status}")
    public ResponseEntity<ApiResponse<List<OrderResponse>>> getOrdersByStatus(
            @PathVariable OrderStatus status) {

        List<OrderResponse> response =
                orderService.getOrdersByStatus(status);

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Orders retrieved successfully",
                        response
                )
        );
    }

    // Get any order by order number
    @GetMapping("/{orderNumber}")
    public ResponseEntity<ApiResponse<OrderResponse>> getOrderByNumber(
            @PathVariable String orderNumber) {

        OrderResponse response =
                orderService.getAdminOrderByNumber(orderNumber);

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Order retrieved successfully",
                        response
                )
        );
    }

    // Update order status
    @PutMapping("/{orderNumber}/status")
    public ResponseEntity<ApiResponse<OrderResponse>> updateOrderStatus(
            @PathVariable String orderNumber,
            @Valid @RequestBody UpdateOrderStatusRequest request) {

        OrderResponse response = orderService.updateOrderStatus(
                orderNumber,
                request.getStatus()
        );

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Order status updated successfully",
                        response
                )
        );
    }
}
