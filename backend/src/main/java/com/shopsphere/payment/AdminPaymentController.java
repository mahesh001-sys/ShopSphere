
package com.shopsphere.payment;

import com.shopsphere.common.ApiResponse;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/payments")
public class AdminPaymentController {

    private final PaymentService paymentService;

    public AdminPaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    // ADMIN: Get all payments
    @GetMapping
    public ResponseEntity<ApiResponse<List<PaymentResponse>>> getAllPayments() {

        List<PaymentResponse> response =
                paymentService.getAllPayments();

        return ResponseEntity.ok(
                ApiResponse.success(
                        "All payments retrieved successfully",
                        response));
    }

    // ADMIN: Get payments by status
    @GetMapping("/status/{status}")
    public ResponseEntity<ApiResponse<List<PaymentResponse>>> getPaymentsByStatus(
            @PathVariable PaymentStatus status) {

        List<PaymentResponse> response =
                paymentService.getPaymentsByStatus(status);

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Payments retrieved successfully",
                        response));
    }

    // ADMIN: Get payment by transaction ID
    @GetMapping("/{transactionId}")
    public ResponseEntity<ApiResponse<PaymentResponse>> getPaymentByTransactionId(
            @PathVariable String transactionId) {

        PaymentResponse response =
                paymentService.getAdminPaymentByTransactionId(
                        transactionId);

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Payment details retrieved successfully",
                        response));
    }

    // ADMIN: Update payment status
    @PutMapping("/{transactionId}/status")
    public ResponseEntity<ApiResponse<PaymentResponse>> updatePaymentStatus(
            @PathVariable String transactionId,
            @Valid @RequestBody UpdatePaymentStatusRequest request) {

        PaymentResponse response =
                paymentService.updatePaymentStatus(
                        transactionId,
                        request.getStatus());

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Payment status updated successfully",
                        response));
    }
}
