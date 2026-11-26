
package com.shopsphere.order;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class OrderResponse {

    private Long orderId;

    private String orderNumber;

    private Long userId;

    private List<OrderItemResponse> items;

    private Integer totalItems;

    private BigDecimal totalAmount;

    private OrderStatus status;

    private String paymentMethod;

    private String paymentStatus;

    private String shippingAddress;

    private String shippingCity;

    private String shippingState;

    private String shippingCountry;

    private String shippingPostalCode;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
