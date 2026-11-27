package com.shopsphere.payment;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class PaymentResponse {

    private Long paymentId;

    private String transactionId;

    private String orderNumber;

    private Long orderId;

    private String paymentMethod;

    private PaymentStatus status;

    private BigDecimal amount;

    private String failureReason;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}