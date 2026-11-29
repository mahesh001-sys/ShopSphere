
package com.shopsphere.order;

import com.shopsphere.auth.User;
import com.shopsphere.auth.UserRepository;
import com.shopsphere.cart.Cart;
import com.shopsphere.cart.CartItem;
import com.shopsphere.cart.CartRepository;
import com.shopsphere.common.exception.ResourceNotFoundException;
import com.shopsphere.payment.Payment;
import com.shopsphere.payment.PaymentRepository;
import com.shopsphere.payment.PaymentStatus;
import com.shopsphere.product.Product;
import com.shopsphere.product.ProductRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private OrderItemRepository orderItemRepository;

    @Mock
    private CartRepository cartRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private PaymentRepository paymentRepository;

    @InjectMocks
    private OrderService orderService;

    private User user;
    private Product product;
    private Cart cart;
    private CartItem cartItem;

    @BeforeEach
    void setUp() {

        user = new User();
        user.setId(1L);
        user.setFullName("Mahesh Kumar");
        user.setEmail("mahesh@gmail.com");
        user.setPassword("encoded-password");
        user.setRole(com.shopsphere.auth.Role.CUSTOMER);
        user.setActive(true);

        product = createProduct();

        cart = new Cart();
        cart.setId(1L);
        cart.setUser(user);
        cart.setItems(new ArrayList<>());

        cartItem = new CartItem();
        cartItem.setId(1L);
        cartItem.setProduct(product);
        cartItem.setQuantity(2);
        cartItem.setUnitPrice(new BigDecimal("100.00"));
        cartItem.setSubtotal(new BigDecimal("200.00"));

        cart.addItem(cartItem);
        cart.setTotalAmount(new BigDecimal("200.00"));
    }

    @Test
    void placeOrderShouldCreateOrderAndDeductStock() {

        mockUserAndCart();

        when(orderRepository.existsByOrderNumber(anyString()))
                .thenReturn(false);

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        when(orderRepository.save(any(Order.class)))
                .thenAnswer(invocation -> {
                    Order saved = invocation.getArgument(0);
                    saved.setId(10L);
                    return saved;
                });

        OrderResponse response =
                orderService.placeOrder("mahesh@gmail.com", createRequest());

        assertNotNull(response.getOrderNumber());
        assertTrue(response.getOrderNumber().startsWith("SS-"));
        assertEquals(10L, response.getOrderId());
        assertEquals(OrderStatus.PLACED, response.getStatus());
        assertEquals("UPI", response.getPaymentMethod());
        assertEquals("PENDING", response.getPaymentStatus());
        assertEquals(2, response.getTotalItems());
        assertEquals(new BigDecimal("200.00"), response.getTotalAmount());
        assertEquals(1, response.getItems().size());

        assertEquals(8, product.getStock());
        assertTrue(cart.getItems().isEmpty());
        assertEquals(BigDecimal.ZERO, cart.getTotalAmount());

        verify(productRepository).save(product);
        verify(orderRepository).save(any(Order.class));
        verify(cartRepository).save(cart);
    }

    @Test
    void placeOrderShouldRejectUnknownUser() {

        when(userRepository.findByEmailIgnoreCase("unknown@gmail.com"))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> orderService.placeOrder(
                        "unknown@gmail.com",
                        createRequest()
                )
        );

        verifyNoInteractions(cartRepository, orderRepository);
    }

    @Test
    void placeOrderShouldRejectMissingCart() {

        when(userRepository.findByEmailIgnoreCase("mahesh@gmail.com"))
                .thenReturn(Optional.of(user));

        when(cartRepository.findCartWithItemsByUserId(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> orderService.placeOrder(
                        "mahesh@gmail.com",
                        createRequest()
                )
        );

        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void placeOrderShouldRejectEmptyCart() {

        cart.getItems().clear();

        mockUserAndCart();

        assertThrows(
                IllegalArgumentException.class,
                () -> orderService.placeOrder(
                        "mahesh@gmail.com",
                        createRequest()
                )
        );

        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void placeOrderShouldRejectMissingProduct() {

        mockUserAndCart();

        when(productRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> orderService.placeOrder(
                        "mahesh@gmail.com",
                        createRequest()
                )
        );

        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void placeOrderShouldRejectInactiveProduct() {

        product.setActive(false);

        mockUserAndCart();

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        assertThrows(
                IllegalArgumentException.class,
                () -> orderService.placeOrder(
                        "mahesh@gmail.com",
                        createRequest()
                )
        );

        verify(productRepository, never()).save(any(Product.class));
        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void placeOrderShouldRejectInsufficientStock() {

        product.setStock(1);

        mockUserAndCart();

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> orderService.placeOrder(
                        "mahesh@gmail.com",
                        createRequest()
                )
        );

        assertTrue(exception.getMessage().contains("Insufficient stock"));
        assertEquals(1, product.getStock());

        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void getAllOrdersShouldReturnOrderResponses() {

        Order order = createOrder(OrderStatus.PLACED);

        when(orderRepository.findAllByOrderByCreatedAtDesc())
                .thenReturn(List.of(order));

        List<OrderResponse> responses = orderService.getAllOrders();

        assertEquals(1, responses.size());
        assertEquals("SS-TEST-001", responses.get(0).getOrderNumber());
        assertEquals(OrderStatus.PLACED, responses.get(0).getStatus());
    }

    @Test
    void getOrdersByStatusShouldReturnMatchingOrders() {

        Order order = createOrder(OrderStatus.SHIPPED);

        when(orderRepository.findByStatusOrderByCreatedAtDesc(
                OrderStatus.SHIPPED
        )).thenReturn(List.of(order));

        List<OrderResponse> responses =
                orderService.getOrdersByStatus(OrderStatus.SHIPPED);

        assertEquals(1, responses.size());
        assertEquals(OrderStatus.SHIPPED, responses.get(0).getStatus());
    }

    @Test
    void getAdminOrderByNumberShouldReturnOrder() {

        Order order = createOrder(OrderStatus.PLACED);

        when(orderRepository.findByOrderNumber("SS-TEST-001"))
                .thenReturn(Optional.of(order));

        OrderResponse response =
                orderService.getAdminOrderByNumber("SS-TEST-001");

        assertEquals("SS-TEST-001", response.getOrderNumber());
    }

    @Test
    void getAdminOrderByNumberShouldRejectUnknownOrder() {

        when(orderRepository.findByOrderNumber("UNKNOWN"))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> orderService.getAdminOrderByNumber("UNKNOWN")
        );
    }

    @Test
    void updateOrderStatusShouldAllowValidTransition() {

        Order order = createOrder(OrderStatus.PLACED);

        when(orderRepository.findByOrderNumber("SS-TEST-001"))
                .thenReturn(Optional.of(order));

        when(orderRepository.save(order)).thenReturn(order);

        OrderResponse response = orderService.updateOrderStatus(
                "SS-TEST-001",
                OrderStatus.CONFIRMED
        );

        assertEquals(OrderStatus.CONFIRMED, response.getStatus());
        verify(orderRepository).save(order);
    }

    @Test
    void updateOrderStatusShouldRejectNullStatus() {

        assertThrows(
                IllegalArgumentException.class,
                () -> orderService.updateOrderStatus(
                        "SS-TEST-001",
                        null
                )
        );

        verifyNoInteractions(orderRepository);
    }

    @Test
    void updateOrderStatusShouldRejectUnknownOrder() {

        when(orderRepository.findByOrderNumber("UNKNOWN"))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> orderService.updateOrderStatus("UNKNOWN", OrderStatus.SHIPPED)
        );
    }

    @Test
    void updateOrderStatusShouldRejectSameStatus() {

        Order order = createOrder(OrderStatus.PLACED);

        when(orderRepository.findByOrderNumber("SS-TEST-001"))
                .thenReturn(Optional.of(order));

        assertThrows(
                IllegalArgumentException.class,
                () -> orderService.updateOrderStatus(
                        "SS-TEST-001",
                        OrderStatus.PLACED
                )
        );

        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void updateOrderStatusShouldRejectInvalidTransition() {

        Order order = createOrder(OrderStatus.PLACED);

        when(orderRepository.findByOrderNumber("SS-TEST-001"))
                .thenReturn(Optional.of(order));

        assertThrows(
                IllegalArgumentException.class,
                () -> orderService.updateOrderStatus(
                        "SS-TEST-001",
                        OrderStatus.DELIVERED
                )
        );

        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void updateOrderStatusShouldRestoreStockAndFailPendingPayment() {

        Order order = createOrder(OrderStatus.PLACED);

        product.setStock(8);

        Payment payment = createPendingPayment(order);

        when(orderRepository.findByOrderNumber("SS-TEST-001"))
                .thenReturn(Optional.of(order));

        when(paymentRepository.findByOrderId(10L))
                .thenReturn(Optional.of(payment));

        when(orderRepository.save(order)).thenReturn(order);

        OrderResponse response = orderService.updateOrderStatus(
                "SS-TEST-001",
                OrderStatus.CANCELLED
        );

        assertEquals(OrderStatus.CANCELLED, response.getStatus());
        assertEquals(10, product.getStock());
        assertEquals(PaymentStatus.FAILED, payment.getStatus());
        assertEquals("Order cancelled", payment.getFailureReason());
        assertEquals("FAILED", order.getPaymentStatus());

        verify(productRepository).save(product);
        verify(paymentRepository).save(payment);
        verify(orderRepository).save(order);
    }

    @Test
    void getMyOrdersShouldReturnOnlyUsersOrders() {

        Order order = createOrder(OrderStatus.PLACED);

        when(userRepository.findByEmailIgnoreCase("mahesh@gmail.com"))
                .thenReturn(Optional.of(user));

        when(orderRepository.findByUserIdOrderByCreatedAtDesc(1L))
                .thenReturn(List.of(order));

        List<OrderResponse> responses =
                orderService.getMyOrders("mahesh@gmail.com");

        assertEquals(1, responses.size());
        assertEquals("SS-TEST-001", responses.get(0).getOrderNumber());
    }

    @Test
    void getOrderByNumberShouldReturnUsersOrder() {

        Order order = createOrder(OrderStatus.PLACED);

        when(userRepository.findByEmailIgnoreCase("mahesh@gmail.com"))
                .thenReturn(Optional.of(user));

        when(orderRepository.findByOrderNumberAndUserId(
                "SS-TEST-001",
                1L
        )).thenReturn(Optional.of(order));

        OrderResponse response = orderService.getOrderByNumber(
                "mahesh@gmail.com",
                "SS-TEST-001"
        );

        assertEquals("SS-TEST-001", response.getOrderNumber());
    }

    @Test
    void getOrderByNumberShouldRejectOrderNotOwnedByUser() {

        when(userRepository.findByEmailIgnoreCase("mahesh@gmail.com"))
                .thenReturn(Optional.of(user));

        when(orderRepository.findByOrderNumberAndUserId(
                "SS-TEST-001",
                1L
        )).thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> orderService.getOrderByNumber(
                        "mahesh@gmail.com",
                        "SS-TEST-001"
                )
        );
    }

    @Test
    void cancelOrderShouldRestoreStockAndFailPendingPayment() {

        Order order = createOrder(OrderStatus.CONFIRMED);

        product.setStock(8);

        Payment payment = createPendingPayment(order);

        when(userRepository.findByEmailIgnoreCase("mahesh@gmail.com"))
                .thenReturn(Optional.of(user));

        when(orderRepository.findByOrderNumberAndUserId(
                "SS-TEST-001",
                1L
        )).thenReturn(Optional.of(order));

        when(paymentRepository.findByOrderId(10L))
                .thenReturn(Optional.of(payment));

        when(orderRepository.save(order)).thenReturn(order);

        OrderResponse response = orderService.cancelOrder(
                "mahesh@gmail.com",
                "SS-TEST-001"
        );

        assertEquals(OrderStatus.CANCELLED, response.getStatus());
        assertEquals(10, product.getStock());
        assertEquals(PaymentStatus.FAILED, payment.getStatus());
        assertEquals("FAILED", order.getPaymentStatus());

        verify(productRepository).save(product);
        verify(paymentRepository).save(payment);
        verify(orderRepository).save(order);
    }

    @Test
    void cancelOrderShouldRejectShippedOrder() {

        Order order = createOrder(OrderStatus.SHIPPED);

        when(userRepository.findByEmailIgnoreCase("mahesh@gmail.com"))
                .thenReturn(Optional.of(user));

        when(orderRepository.findByOrderNumberAndUserId(
                "SS-TEST-001",
                1L
        )).thenReturn(Optional.of(order));

        assertThrows(
                IllegalArgumentException.class,
                () -> orderService.cancelOrder(
                        "mahesh@gmail.com",
                        "SS-TEST-001"
                )
        );

        verify(orderRepository, never()).save(any(Order.class));
        verifyNoInteractions(paymentRepository);
    }

    @Test
    void cancelOrderShouldRejectUnknownOrder() {

        when(userRepository.findByEmailIgnoreCase("mahesh@gmail.com"))
                .thenReturn(Optional.of(user));

        when(orderRepository.findByOrderNumberAndUserId(
                "UNKNOWN",
                1L
        )).thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> orderService.cancelOrder(
                        "mahesh@gmail.com",
                        "UNKNOWN"
                )
        );
    }

    private void mockUserAndCart() {

        when(userRepository.findByEmailIgnoreCase("mahesh@gmail.com"))
                .thenReturn(Optional.of(user));

        when(cartRepository.findCartWithItemsByUserId(1L))
                .thenReturn(Optional.of(cart));
    }

    private Product createProduct() {

        Product item = new Product();

        item.setId(1L);
        item.setName("Samsung S25");
        item.setDescription("Samsung smartphone");
        item.setPrice(new BigDecimal("100.00"));
        item.setStock(10);
        item.setImageUrl("https://example.com/samsung.jpg");
        item.setActive(true);

        return item;
    }

    private PlaceOrderRequest createRequest() {

        PlaceOrderRequest request = new PlaceOrderRequest();

        request.setShippingAddress("123 Main Road");
        request.setShippingCity("Hyderabad");
        request.setShippingState("Telangana");
        request.setShippingCountry("India");
        request.setShippingPostalCode("500081");
        request.setPaymentMethod("UPI");

        return request;
    }

    private Order createOrder(OrderStatus status) {

        Order order = new Order();

        order.setId(10L);
        order.setOrderNumber("SS-TEST-001");
        order.setUser(user);
        order.setStatus(status);
        order.setPaymentMethod("UPI");
        order.setPaymentStatus("PENDING");
        order.setShippingAddress("123 Main Road");
        order.setShippingCity("Hyderabad");
        order.setShippingState("Telangana");
        order.setShippingCountry("India");
        order.setShippingPostalCode("500081");
        order.setTotalAmount(new BigDecimal("200.00"));

        OrderItem item = new OrderItem();

        item.setId(20L);
        item.setProduct(product);
        item.setProductName(product.getName());
        item.setImageUrl(product.getImageUrl());
        item.setQuantity(2);
        item.setUnitPrice(new BigDecimal("100.00"));
        item.setSubtotal(new BigDecimal("200.00"));

        order.addItem(item);

        return order;
    }

    private Payment createPendingPayment(Order order) {

        Payment payment = new Payment();

        payment.setId(30L);
        payment.setOrder(order);
        payment.setTransactionId("TXN-TEST-001");
        payment.setPaymentMethod("UPI");
        payment.setStatus(PaymentStatus.PENDING);
        payment.setAmount(new BigDecimal("200.00"));

        return payment;
    }
}
