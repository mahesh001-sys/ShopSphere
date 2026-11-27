package com.shopsphere.payment;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PaymentRequest {

    @NotBlank(message = "Order number is required")
    private String orderNumber;

    @NotBlank(message = "Payment method is required")
    @Pattern(
            regexp = "UPI|CARD|NET_BANKING",
            message = "Payment method must be UPI, CARD, or NET_BANKING"
    )
    private String paymentMethod;
}