
package com.shopsphere.payment;

import com.shopsphere.auth.User;
import com.shopsphere.auth.UserRepository;
import com.shopsphere.common.exception.ResourceNotFoundException;
import com.shopsphere.order.Order;
import com.shopsphere.order.OrderRepository;
import com.shopsphere.order.OrderStatus;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;

    public PaymentService(
            PaymentRepository paymentRepository,
            OrderRepository orderRepository,
            UserRepository userRepository) {

        this.paymentRepository = paymentRepository;
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
    }

    // CUSTOMER: Initiate payment
    public PaymentResponse initiatePayment(
            String email,
            PaymentRequest request) {

        User user = findUser(email);

        Order order = orderRepository
                .findByOrderNumberAndUserId(
                        request.getOrderNumber(),
                        user.getId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Order not found: " + request.getOrderNumber()));

        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw new IllegalArgumentException(
                    "Payment cannot be initiated for a cancelled order.");
        }

        if (order.getStatus() == OrderStatus.DELIVERED) {
            throw new IllegalArgumentException(
                    "Payment cannot be initiated for a delivered order.");
        }

        String orderPaymentMethod = order.getPaymentMethod();

        if (orderPaymentMethod == null) {
            throw new IllegalArgumentException(
                    "Order payment method is missing.");
        }

        if ("COD".equalsIgnoreCase(orderPaymentMethod)) {
            throw new IllegalArgumentException(
                    "Online payment is not required for Cash on Delivery.");
        }

        if (!orderPaymentMethod.equalsIgnoreCase(
                request.getPaymentMethod())) {
            throw new IllegalArgumentException(
                    "Payment method does not match the order payment method.");
        }

        if (PaymentStatus.SUCCESS.name().equalsIgnoreCase(
                order.getPaymentStatus())) {
            throw new IllegalArgumentException(
                    "This order has already been paid.");
        }

        if (paymentRepository.existsByOrderId(order.getId())) {
            throw new IllegalArgumentException(
                    "A payment transaction already exists for this order.");
        }

        Payment payment = new Payment();
        payment.setOrder(order);
        payment.setTransactionId(generateTransactionId());
        payment.setPaymentMethod(orderPaymentMethod);
        payment.setAmount(order.getTotalAmount());
        payment.setStatus(PaymentStatus.PENDING);

        order.setPaymentStatus(PaymentStatus.PENDING.name());

        Payment savedPayment = paymentRepository.save(payment);
        orderRepository.save(order);

        return buildPaymentResponse(savedPayment);
    }

    // CUSTOMER: Confirm simulated payment
    public PaymentResponse confirmSimulatedPayment(
            String email,
            String transactionId) {

        User user = findUser(email);

        Payment payment = paymentRepository
                .findByTransactionId(transactionId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Payment transaction not found: " + transactionId));

        Order order = payment.getOrder();

        if (!order.getUser().getId().equals(user.getId())) {
            throw new ResourceNotFoundException(
                    "Payment transaction not found: " + transactionId);
        }

        if (payment.getStatus() != PaymentStatus.PENDING) {
            throw new IllegalArgumentException(
                    "This payment is already " + payment.getStatus() + ".");
        }

        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw new IllegalArgumentException(
                    "Payment cannot be confirmed for a cancelled order.");
        }

        if (order.getStatus() == OrderStatus.DELIVERED) {
            throw new IllegalArgumentException(
                    "Payment cannot be confirmed for a delivered order.");
        }

        payment.setStatus(PaymentStatus.SUCCESS);
        order.setPaymentStatus(PaymentStatus.SUCCESS.name());

        Payment updatedPayment = paymentRepository.save(payment);
        orderRepository.save(order);

        return buildPaymentResponse(updatedPayment);
    }

    // CUSTOMER: Get payment history
    @Transactional(readOnly = true)
    public List<PaymentResponse> getMyPayments(String email) {

        User user = findUser(email);

        return paymentRepository
                .findByOrderUserIdOrderByCreatedAtDesc(user.getId())
                .stream()
                .map(this::buildPaymentResponse)
                .toList();
    }

    // CUSTOMER: Get payment by transaction ID
    @Transactional(readOnly = true)
    public PaymentResponse getMyPaymentByTransactionId(
            String email,
            String transactionId) {

        User user = findUser(email);

        Payment payment = paymentRepository
                .findByTransactionIdAndOrderUserId(
                        transactionId,
                        user.getId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Payment transaction not found: " + transactionId));

        return buildPaymentResponse(payment);
    }

    // ADMIN: Get all payments
    @Transactional(readOnly = true)
    public List<PaymentResponse> getAllPayments() {

        return paymentRepository
                .findAllByOrderByCreatedAtDesc()
                .stream()
                .map(this::buildPaymentResponse)
                .toList();
    }

    // ADMIN: Get payments by status
    @Transactional(readOnly = true)
    public List<PaymentResponse> getPaymentsByStatus(
            PaymentStatus status) {

        if (status == null) {
            throw new IllegalArgumentException(
                    "Payment status is required.");
        }

        return paymentRepository
                .findByStatusOrderByCreatedAtDesc(status)
                .stream()
                .map(this::buildPaymentResponse)
                .toList();
    }

    // ADMIN: Get payment by transaction ID
    @Transactional(readOnly = true)
    public PaymentResponse getAdminPaymentByTransactionId(
            String transactionId) {

        Payment payment = paymentRepository
                .findByTransactionId(transactionId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Payment transaction not found: " + transactionId));

        return buildPaymentResponse(payment);
    }

    // ADMIN: Update payment status
    public PaymentResponse updatePaymentStatus(
            String transactionId,
            PaymentStatus newStatus) {

        if (newStatus == null) {
            throw new IllegalArgumentException(
                    "Payment status is required.");
        }

        Payment payment = paymentRepository
                .findByTransactionId(transactionId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Payment transaction not found: " + transactionId));

        PaymentStatus currentStatus = payment.getStatus();
        Order order = payment.getOrder();

        boolean validTransition = switch (currentStatus) {
            case PENDING ->
                    newStatus == PaymentStatus.SUCCESS
                            || newStatus == PaymentStatus.FAILED;

            case SUCCESS ->
                    newStatus == PaymentStatus.REFUNDED;

            case FAILED, REFUNDED -> false;
        };

        if (!validTransition) {
            throw new IllegalArgumentException(
                    "Invalid payment status transition from "
                            + currentStatus + " to " + newStatus + ".");
        }

        if (newStatus == PaymentStatus.SUCCESS
                && order.getStatus() == OrderStatus.CANCELLED) {
            throw new IllegalArgumentException(
                    "Payment cannot be marked successful for a cancelled order.");
        }

        payment.setStatus(newStatus);
        order.setPaymentStatus(newStatus.name());

        Payment updatedPayment = paymentRepository.save(payment);
        orderRepository.save(order);

        return buildPaymentResponse(updatedPayment);
    }

    // Find user by email
    private User findUser(String email) {

        return userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User account not found."));
    }

    // Generate unique transaction ID
    private String generateTransactionId() {

        String transactionId;

        do {
            transactionId = "TXN-"
                    + UUID.randomUUID()
                            .toString()
                            .replace("-", "")
                            .substring(0, 16)
                            .toUpperCase();

        } while (paymentRepository
                .findByTransactionId(transactionId)
                .isPresent());

        return transactionId;
    }

    // Build payment response
    private PaymentResponse buildPaymentResponse(Payment payment) {

        Order order = payment.getOrder();

        return new PaymentResponse(
                payment.getId(),
                payment.getTransactionId(),
                order.getOrderNumber(),
                order.getId(),
                payment.getPaymentMethod(),
                payment.getStatus(),
                payment.getAmount(),
                payment.getFailureReason(),
                payment.getCreatedAt(),
                payment.getUpdatedAt()
        );
    }
}
