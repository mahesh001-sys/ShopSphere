package com.shopsphere.payment;

import com.shopsphere.common.ApiResponse;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    // CUSTOMER: Initiate payment
    @PostMapping("/initiate")
    public ResponseEntity<ApiResponse<PaymentResponse>> initiatePayment(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody PaymentRequest request) {

        PaymentResponse response = paymentService.initiatePayment(
                userDetails.getUsername(), request);

        return ResponseEntity.status(HttpStatus.CREATED).body(
                ApiResponse.success(
                        "Payment initiated successfully", response));
    }

    // CUSTOMER: Confirm simulated payment
    @PostMapping("/{transactionId}/confirm")
    public ResponseEntity<ApiResponse<PaymentResponse>> confirmPayment(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable String transactionId) {

        PaymentResponse response = paymentService.confirmSimulatedPayment(
                userDetails.getUsername(), transactionId);

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Simulated payment completed successfully", response));
    }

    // CUSTOMER: Get payment history
    @GetMapping
    public ResponseEntity<ApiResponse<List<PaymentResponse>>> getMyPayments(
            @AuthenticationPrincipal UserDetails userDetails) {

        List<PaymentResponse> response =
                paymentService.getMyPayments(userDetails.getUsername());

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Payment history retrieved successfully", response));
    }

    // CUSTOMER: Get payment by transaction ID
    @GetMapping("/{transactionId}")
    public ResponseEntity<ApiResponse<PaymentResponse>> getMyPaymentByTransactionId(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable String transactionId) {

        PaymentResponse response =
                paymentService.getMyPaymentByTransactionId(
                        userDetails.getUsername(), transactionId);

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Payment details retrieved successfully", response));
    }
}