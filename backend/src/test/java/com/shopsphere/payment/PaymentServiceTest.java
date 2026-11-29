
package com.shopsphere.payment;

import com.shopsphere.auth.User;
import com.shopsphere.auth.UserRepository;
import com.shopsphere.common.exception.ResourceNotFoundException;
import com.shopsphere.order.Order;
import com.shopsphere.order.OrderRepository;
import com.shopsphere.order.OrderStatus;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private PaymentService paymentService;

    private User user;
    private User anotherUser;
    private Order order;
    private Payment payment;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setFullName("Mahesh Kumar");
        user.setEmail("mahesh@example.com");

        anotherUser = new User();
        anotherUser.setId(2L);
        anotherUser.setFullName("Another User");
        anotherUser.setEmail("another@example.com");

        order = createOrder();

        payment = createPayment(order);
        payment.setId(10L);
        payment.setTransactionId("TXN-1234567890ABCDEF");
    }

    // --------------------------------------------------
    // INITIATE PAYMENT
    // --------------------------------------------------

    @Test
    void initiatePaymentShouldCreatePendingPayment() {

        PaymentRequest request = createRequest("ORD-100", "UPI");

        mockUserAndOrder();

        when(paymentRepository.findByTransactionId(anyString()))
                .thenReturn(Optional.empty());

        when(paymentRepository.save(any(Payment.class)))
                .thenAnswer(invocation -> {
                    Payment saved = invocation.getArgument(0);
                    saved.setId(10L);
                    return saved;
                });

        when(orderRepository.save(any(Order.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        PaymentResponse response =
                paymentService.initiatePayment("mahesh@example.com", request);

        assertNotNull(response.getTransactionId());
        assertTrue(response.getTransactionId().startsWith("TXN-"));
        assertEquals("ORD-100", response.getOrderNumber());
        assertEquals(10L, response.getPaymentId());
        assertEquals("UPI", response.getPaymentMethod());
        assertEquals(PaymentStatus.PENDING, response.getStatus());
        assertEquals(new BigDecimal("500.00"), response.getAmount());
        assertEquals("PENDING", order.getPaymentStatus());

        verify(paymentRepository).save(any(Payment.class));
        verify(orderRepository).save(order);
    }

    @Test
    void initiatePaymentShouldRejectUnknownUser() {

        when(userRepository.findByEmailIgnoreCase("unknown@example.com"))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> paymentService.initiatePayment(
                        "unknown@example.com",
                        createRequest("ORD-100", "UPI"))
        );

        verifyNoInteractions(orderRepository, paymentRepository);
    }

    @Test
    void initiatePaymentShouldRejectUnknownOrder() {

        when(userRepository.findByEmailIgnoreCase("mahesh@example.com"))
                .thenReturn(Optional.of(user));

        when(orderRepository.findByOrderNumberAndUserId("ORD-100", 1L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> paymentService.initiatePayment(
                        "mahesh@example.com",
                        createRequest("ORD-100", "UPI"))
        );

        verify(paymentRepository, never()).save(any());
    }

    @Test
    void initiatePaymentShouldRejectCancelledOrder() {

        order.setStatus(OrderStatus.CANCELLED);
        mockUserAndOrder();

        assertThrows(
                IllegalArgumentException.class,
                () -> paymentService.initiatePayment(
                        "mahesh@example.com",
                        createRequest("ORD-100", "UPI"))
        );

        verify(paymentRepository, never()).save(any());
    }

    @Test
    void initiatePaymentShouldRejectDeliveredOrder() {

        order.setStatus(OrderStatus.DELIVERED);
        mockUserAndOrder();

        assertThrows(
                IllegalArgumentException.class,
                () -> paymentService.initiatePayment(
                        "mahesh@example.com",
                        createRequest("ORD-100", "UPI"))
        );

        verify(paymentRepository, never()).save(any());
    }

    @Test
    void initiatePaymentShouldRejectMissingOrderPaymentMethod() {

        order.setPaymentMethod(null);
        mockUserAndOrder();

        assertThrows(
                IllegalArgumentException.class,
                () -> paymentService.initiatePayment(
                        "mahesh@example.com",
                        createRequest("ORD-100", "UPI"))
        );
    }

    @Test
    void initiatePaymentShouldRejectCashOnDelivery() {

        order.setPaymentMethod("COD");
        mockUserAndOrder();

        assertThrows(
                IllegalArgumentException.class,
                () -> paymentService.initiatePayment(
                        "mahesh@example.com",
                        createRequest("ORD-100", "COD"))
        );
    }

    @Test
    void initiatePaymentShouldRejectMismatchedPaymentMethod() {

        mockUserAndOrder();

        assertThrows(
                IllegalArgumentException.class,
                () -> paymentService.initiatePayment(
                        "mahesh@example.com",
                        createRequest("ORD-100", "CARD"))
        );
    }

    @Test
    void initiatePaymentShouldRejectAlreadyPaidOrder() {

        order.setPaymentStatus("SUCCESS");
        mockUserAndOrder();

        assertThrows(
                IllegalArgumentException.class,
                () -> paymentService.initiatePayment(
                        "mahesh@example.com",
                        createRequest("ORD-100", "UPI"))
        );

        verify(paymentRepository, never()).save(any());
    }

    @Test
    void initiatePaymentShouldRejectExistingTransaction() {

        mockUserAndOrder();

        when(paymentRepository.existsByOrderId(100L))
                .thenReturn(true);

        assertThrows(
                IllegalArgumentException.class,
                () -> paymentService.initiatePayment(
                        "mahesh@example.com",
                        createRequest("ORD-100", "UPI"))
        );

        verify(paymentRepository, never()).save(any());
    }

    // --------------------------------------------------
    // CONFIRM SIMULATED PAYMENT
    // --------------------------------------------------

    @Test
    void confirmPaymentShouldMarkPaymentSuccessful() {

        mockUserAndPayment();

        when(paymentRepository.findByTransactionId(
                payment.getTransactionId()))
                .thenReturn(Optional.of(payment));

        when(paymentRepository.save(payment))
                .thenReturn(payment);

        when(orderRepository.save(order))
                .thenReturn(order);

        PaymentResponse response =
                paymentService.confirmSimulatedPayment(
                        "mahesh@example.com",
                        payment.getTransactionId());

        assertEquals(PaymentStatus.SUCCESS, response.getStatus());
        assertEquals("SUCCESS", order.getPaymentStatus());

        verify(paymentRepository).save(payment);
        verify(orderRepository).save(order);
    }

    @Test
    void confirmPaymentShouldRejectUnknownUser() {

        when(userRepository.findByEmailIgnoreCase("unknown@example.com"))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> paymentService.confirmSimulatedPayment(
                        "unknown@example.com",
                        payment.getTransactionId())
        );

        verify(paymentRepository, never()).save(any());
    }

    @Test
    void confirmPaymentShouldRejectUnknownTransaction() {

        when(userRepository.findByEmailIgnoreCase("mahesh@example.com"))
                .thenReturn(Optional.of(user));

        when(paymentRepository.findByTransactionId("UNKNOWN"))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> paymentService.confirmSimulatedPayment(
                        "mahesh@example.com",
                        "UNKNOWN")
        );
    }

    @Test
    void confirmPaymentShouldRejectPaymentOwnedByAnotherUser() {

        mockUserAndPayment();

        when(paymentRepository.findByTransactionId(
                payment.getTransactionId()))
                .thenReturn(Optional.of(payment));

        payment.getOrder().setUser(anotherUser);

        assertThrows(
                ResourceNotFoundException.class,
                () -> paymentService.confirmSimulatedPayment(
                        "mahesh@example.com",
                        payment.getTransactionId())
        );

        verify(paymentRepository, never()).save(any());
    }

    @Test
    void confirmPaymentShouldRejectAlreadySuccessfulPayment() {

        payment.setStatus(PaymentStatus.SUCCESS);
        mockUserAndPayment();

        when(paymentRepository.findByTransactionId(
                payment.getTransactionId()))
                .thenReturn(Optional.of(payment));

        assertThrows(
                IllegalArgumentException.class,
                () -> paymentService.confirmSimulatedPayment(
                        "mahesh@example.com",
                        payment.getTransactionId())
        );

        verify(paymentRepository, never()).save(any());
    }

    @Test
    void confirmPaymentShouldRejectFailedPayment() {

        payment.setStatus(PaymentStatus.FAILED);
        mockUserAndPayment();

        when(paymentRepository.findByTransactionId(
                payment.getTransactionId()))
                .thenReturn(Optional.of(payment));

        assertThrows(
                IllegalArgumentException.class,
                () -> paymentService.confirmSimulatedPayment(
                        "mahesh@example.com",
                        payment.getTransactionId())
        );
    }

    @Test
    void confirmPaymentShouldRejectCancelledOrder() {

        order.setStatus(OrderStatus.CANCELLED);
        mockUserAndPayment();

        when(paymentRepository.findByTransactionId(
                payment.getTransactionId()))
                .thenReturn(Optional.of(payment));

        assertThrows(
                IllegalArgumentException.class,
                () -> paymentService.confirmSimulatedPayment(
                        "mahesh@example.com",
                        payment.getTransactionId())
        );

        verify(paymentRepository, never()).save(any());
    }

    @Test
    void confirmPaymentShouldRejectDeliveredOrder() {

        order.setStatus(OrderStatus.DELIVERED);
        mockUserAndPayment();

        when(paymentRepository.findByTransactionId(
                payment.getTransactionId()))
                .thenReturn(Optional.of(payment));

        assertThrows(
                IllegalArgumentException.class,
                () -> paymentService.confirmSimulatedPayment(
                        "mahesh@example.com",
                        payment.getTransactionId())
        );
    }

    // --------------------------------------------------
    // CUSTOMER PAYMENT HISTORY
    // --------------------------------------------------

    @Test
    void getMyPaymentsShouldReturnCustomerPayments() {

        when(userRepository.findByEmailIgnoreCase("mahesh@example.com"))
                .thenReturn(Optional.of(user));

        when(paymentRepository.findByOrderUserIdOrderByCreatedAtDesc(1L))
                .thenReturn(List.of(payment));

        List<PaymentResponse> responses =
                paymentService.getMyPayments("mahesh@example.com");

        assertEquals(1, responses.size());
        assertEquals(payment.getTransactionId(),
                responses.get(0).getTransactionId());

        verify(paymentRepository)
                .findByOrderUserIdOrderByCreatedAtDesc(1L);
    }

    @Test
    void getMyPaymentsShouldReturnEmptyListWhenNoPaymentsExist() {

        when(userRepository.findByEmailIgnoreCase("mahesh@example.com"))
                .thenReturn(Optional.of(user));

        when(paymentRepository.findByOrderUserIdOrderByCreatedAtDesc(1L))
                .thenReturn(List.of());

        List<PaymentResponse> responses =
                paymentService.getMyPayments("mahesh@example.com");

        assertTrue(responses.isEmpty());
    }

    @Test
    void getMyPaymentByTransactionIdShouldReturnOwnedPayment() {

        when(userRepository.findByEmailIgnoreCase("mahesh@example.com"))
                .thenReturn(Optional.of(user));

        when(paymentRepository.findByTransactionIdAndOrderUserId(
                payment.getTransactionId(), 1L))
                .thenReturn(Optional.of(payment));

        PaymentResponse response =
                paymentService.getMyPaymentByTransactionId(
                        "mahesh@example.com",
                        payment.getTransactionId());

        assertEquals(payment.getTransactionId(),
                response.getTransactionId());
        assertEquals(PaymentStatus.PENDING, response.getStatus());
    }

    @Test
    void getMyPaymentByTransactionIdShouldRejectUnknownPayment() {

        when(userRepository.findByEmailIgnoreCase("mahesh@example.com"))
                .thenReturn(Optional.of(user));

        when(paymentRepository.findByTransactionIdAndOrderUserId(
                "UNKNOWN", 1L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> paymentService.getMyPaymentByTransactionId(
                        "mahesh@example.com",
                        "UNKNOWN")
        );
    }

    // --------------------------------------------------
    // ADMIN PAYMENT RETRIEVAL
    // --------------------------------------------------

    @Test
    void getAllPaymentsShouldReturnAllPayments() {

        when(paymentRepository.findAllByOrderByCreatedAtDesc())
                .thenReturn(List.of(payment));

        List<PaymentResponse> responses =
                paymentService.getAllPayments();

        assertEquals(1, responses.size());
        assertEquals(payment.getTransactionId(),
                responses.get(0).getTransactionId());
    }

    @Test
    void getPaymentsByStatusShouldReturnMatchingPayments() {

        when(paymentRepository.findByStatusOrderByCreatedAtDesc(
                PaymentStatus.PENDING))
                .thenReturn(List.of(payment));

        List<PaymentResponse> responses =
                paymentService.getPaymentsByStatus(PaymentStatus.PENDING);

        assertEquals(1, responses.size());
        assertEquals(PaymentStatus.PENDING,
                responses.get(0).getStatus());
    }

    @Test
    void getPaymentsByStatusShouldRejectNullStatus() {

        assertThrows(
                IllegalArgumentException.class,
                () -> paymentService.getPaymentsByStatus(null)
        );

        verify(paymentRepository, never())
                .findByStatusOrderByCreatedAtDesc(any());
    }

    @Test
    void getAdminPaymentByTransactionIdShouldReturnPayment() {

        when(paymentRepository.findByTransactionId(
                payment.getTransactionId()))
                .thenReturn(Optional.of(payment));

        PaymentResponse response =
                paymentService.getAdminPaymentByTransactionId(
                        payment.getTransactionId());

        assertEquals(payment.getTransactionId(),
                response.getTransactionId());
        assertEquals(10L, response.getPaymentId());
    }

    @Test
    void getAdminPaymentByTransactionIdShouldRejectUnknownPayment() {

        when(paymentRepository.findByTransactionId("UNKNOWN"))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> paymentService.getAdminPaymentByTransactionId(
                        "UNKNOWN")
        );
    }

    // --------------------------------------------------
    // ADMIN PAYMENT STATUS UPDATE
    // --------------------------------------------------

    @Test
    void updatePaymentStatusShouldAllowPendingToSuccess() {

        mockPaymentLookup();

        when(paymentRepository.save(any(Payment.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(orderRepository.save(any(Order.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        PaymentResponse response =
                paymentService.updatePaymentStatus(
                        payment.getTransactionId(),
                        PaymentStatus.SUCCESS);

        assertEquals(PaymentStatus.SUCCESS, response.getStatus());
        assertEquals("SUCCESS", order.getPaymentStatus());

        verify(paymentRepository).save(payment);
        verify(orderRepository).save(order);
    }

    @Test
    void updatePaymentStatusShouldAllowPendingToFailed() {

        mockPaymentLookup();

        when(paymentRepository.save(any(Payment.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(orderRepository.save(any(Order.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        PaymentResponse response =
                paymentService.updatePaymentStatus(
                        payment.getTransactionId(),
                        PaymentStatus.FAILED);

        assertEquals(PaymentStatus.FAILED, response.getStatus());
        assertEquals("FAILED", order.getPaymentStatus());

        verify(paymentRepository).save(payment);
        verify(orderRepository).save(order);
    }

    @Test
    void updatePaymentStatusShouldAllowSuccessToRefunded() {

        payment.setStatus(PaymentStatus.SUCCESS);
        order.setPaymentStatus("SUCCESS");

        mockPaymentLookup();

        when(paymentRepository.save(any(Payment.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(orderRepository.save(any(Order.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        PaymentResponse response =
                paymentService.updatePaymentStatus(
                        payment.getTransactionId(),
                        PaymentStatus.REFUNDED);

        assertEquals(PaymentStatus.REFUNDED, response.getStatus());
        assertEquals("REFUNDED", order.getPaymentStatus());

        verify(paymentRepository).save(payment);
        verify(orderRepository).save(order);
    }

    @Test
    void updatePaymentStatusShouldRejectNullStatus() {

        assertThrows(
                IllegalArgumentException.class,
                () -> paymentService.updatePaymentStatus(
                        payment.getTransactionId(),
                        null)
        );

        verify(paymentRepository, never()).save(any());
    }

    @Test
    void updatePaymentStatusShouldRejectUnknownTransaction() {

        when(paymentRepository.findByTransactionId("UNKNOWN"))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> paymentService.updatePaymentStatus(
                        "UNKNOWN",
                        PaymentStatus.SUCCESS)
        );
    }

    @Test
    void updatePaymentStatusShouldRejectPendingToRefunded() {

        mockPaymentLookup();

        assertThrows(
                IllegalArgumentException.class,
                () -> paymentService.updatePaymentStatus(
                        payment.getTransactionId(),
                        PaymentStatus.REFUNDED)
        );

        verify(paymentRepository, never()).save(any());
    }

    @Test
    void updatePaymentStatusShouldRejectPendingToPending() {

        mockPaymentLookup();

        assertThrows(
                IllegalArgumentException.class,
                () -> paymentService.updatePaymentStatus(
                        payment.getTransactionId(),
                        PaymentStatus.PENDING)
        );
    }

    @Test
    void updatePaymentStatusShouldRejectFailedToSuccess() {

        payment.setStatus(PaymentStatus.FAILED);
        mockPaymentLookup();

        assertThrows(
                IllegalArgumentException.class,
                () -> paymentService.updatePaymentStatus(
                        payment.getTransactionId(),
                        PaymentStatus.SUCCESS)
        );
    }

    @Test
    void updatePaymentStatusShouldRejectRefundedToSuccess() {

        payment.setStatus(PaymentStatus.REFUNDED);
        mockPaymentLookup();

        assertThrows(
                IllegalArgumentException.class,
                () -> paymentService.updatePaymentStatus(
                        payment.getTransactionId(),
                        PaymentStatus.SUCCESS)
        );
    }

    @Test
    void updatePaymentStatusShouldRejectSuccessToFailed() {

        payment.setStatus(PaymentStatus.SUCCESS);
        mockPaymentLookup();

        assertThrows(
                IllegalArgumentException.class,
                () -> paymentService.updatePaymentStatus(
                        payment.getTransactionId(),
                        PaymentStatus.FAILED)
        );
    }

    @Test
    void updatePaymentStatusShouldRejectSuccessForCancelledOrder() {

        order.setStatus(OrderStatus.CANCELLED);
        mockPaymentLookup();

        assertThrows(
                IllegalArgumentException.class,
                () -> paymentService.updatePaymentStatus(
                        payment.getTransactionId(),
                        PaymentStatus.SUCCESS)
        );

        verify(paymentRepository, never()).save(any());
        verify(orderRepository, never()).save(any());
    }

    // --------------------------------------------------
    // TEST HELPERS
    // --------------------------------------------------

    private Order createOrder() {

        Order createdOrder = new Order();

        createdOrder.setId(100L);
        createdOrder.setOrderNumber("ORD-100");
        createdOrder.setUser(user);
        createdOrder.setTotalAmount(new BigDecimal("500.00"));
        createdOrder.setStatus(OrderStatus.PLACED);
        createdOrder.setPaymentMethod("UPI");
        createdOrder.setPaymentStatus("PENDING");

        return createdOrder;
    }

    private Payment createPayment(Order targetOrder) {

        Payment createdPayment = new Payment();

        createdPayment.setOrder(targetOrder);
        createdPayment.setTransactionId("TXN-1234567890ABCDEF");
        createdPayment.setPaymentMethod("UPI");
        createdPayment.setStatus(PaymentStatus.PENDING);
        createdPayment.setAmount(new BigDecimal("500.00"));

        return createdPayment;
    }

    private PaymentRequest createRequest(
            String orderNumber,
            String paymentMethod) {

        PaymentRequest request = new PaymentRequest();

        request.setOrderNumber(orderNumber);
        request.setPaymentMethod(paymentMethod);

        return request;
    }

    private void mockUserAndOrder() {

        when(userRepository.findByEmailIgnoreCase("mahesh@example.com"))
                .thenReturn(Optional.of(user));

        when(orderRepository.findByOrderNumberAndUserId("ORD-100", 1L))
                .thenReturn(Optional.of(order));
    }

    private void mockUserAndPayment() {

        when(userRepository.findByEmailIgnoreCase("mahesh@example.com"))
                .thenReturn(Optional.of(user));
    }

    private void mockPaymentLookup() {

        when(paymentRepository.findByTransactionId(
                payment.getTransactionId()))
                .thenReturn(Optional.of(payment));
    }
}
