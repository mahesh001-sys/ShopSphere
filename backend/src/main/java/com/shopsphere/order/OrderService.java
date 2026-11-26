
package com.shopsphere.order;

import com.shopsphere.auth.User;
import com.shopsphere.auth.UserRepository;
import com.shopsphere.cart.Cart;
import com.shopsphere.cart.CartItem;
import com.shopsphere.cart.CartRepository;
import com.shopsphere.exception.ResourceNotFoundException;
import com.shopsphere.product.Product;
import com.shopsphere.product.ProductRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final CartRepository cartRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;

    public OrderService(
            OrderRepository orderRepository,
            OrderItemRepository orderItemRepository,
            CartRepository cartRepository,
            UserRepository userRepository,
            ProductRepository productRepository) {

        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.cartRepository = cartRepository;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
    }

    public OrderResponse placeOrder(
            String email,
            PlaceOrderRequest request) {

        User user = findUser(email);

        Cart cart = cartRepository
                .findCartWithItemsByUserId(user.getId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Your shopping cart is empty."));

        if (cart.getItems().isEmpty()) {
            throw new IllegalArgumentException(
                    "Your shopping cart is empty.");
        }

        Order order = new Order();

        order.setOrderNumber(generateOrderNumber());
        order.setUser(user);
        order.setStatus(OrderStatus.PLACED);
        order.setPaymentMethod(request.getPaymentMethod());
        order.setPaymentStatus("PENDING");

        order.setShippingAddress(request.getShippingAddress());
        order.setShippingCity(request.getShippingCity());
        order.setShippingState(request.getShippingState());
        order.setShippingCountry(request.getShippingCountry());
        order.setShippingPostalCode(request.getShippingPostalCode());

        BigDecimal totalAmount = BigDecimal.ZERO;

        for (CartItem cartItem : cart.getItems()) {

            Product product = productRepository
                    .findById(cartItem.getProduct().getId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Product not found with ID: "
                                    + cartItem.getProduct().getId()));

            if (!Boolean.TRUE.equals(product.getActive())) {
                throw new IllegalArgumentException(
                        "Product is unavailable: " + product.getName());
            }

            if (cartItem.getQuantity() > product.getStock()) {
                throw new IllegalArgumentException(
                        "Insufficient stock for " + product.getName()
                                + ". Available quantity: "
                                + product.getStock());
            }

            OrderItem orderItem = new OrderItem();

            orderItem.setProduct(product);
            orderItem.setProductName(product.getName());
            orderItem.setImageUrl(product.getImageUrl());
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setUnitPrice(product.getPrice());

            BigDecimal subtotal = product.getPrice()
                    .multiply(BigDecimal.valueOf(cartItem.getQuantity()));

            orderItem.setSubtotal(subtotal);

            order.addItem(orderItem);

            totalAmount = totalAmount.add(subtotal);

            product.setStock(
                    product.getStock() - cartItem.getQuantity());

            productRepository.save(product);
        }

        order.setTotalAmount(totalAmount);

        Order savedOrder = orderRepository.save(order);

        cart.getItems().clear();
        cart.setTotalAmount(BigDecimal.ZERO);

        cartRepository.save(cart);

        return buildOrderResponse(savedOrder);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getMyOrders(String email) {

        User user = findUser(email);

        return orderRepository
                .findByUserIdOrderByCreatedAtDesc(user.getId())
                .stream()
                .map(this::buildOrderResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrderByNumber(
            String email,
            String orderNumber) {

        User user = findUser(email);

        Order order = orderRepository
                .findByOrderNumberAndUserId(
                        orderNumber, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Order not found: " + orderNumber));

        return buildOrderResponse(order);
    }

    public OrderResponse cancelOrder(
            String email,
            String orderNumber) {

        User user = findUser(email);

        Order order = orderRepository
                .findByOrderNumberAndUserId(
                        orderNumber, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Order not found: " + orderNumber));

        if (order.getStatus() != OrderStatus.PLACED
                && order.getStatus() != OrderStatus.CONFIRMED) {

            throw new IllegalArgumentException(
                    "This order cannot be cancelled because it is already "
                            + order.getStatus() + ".");
        }

        restoreStock(order);

        order.setStatus(OrderStatus.CANCELLED);

        return buildOrderResponse(orderRepository.save(order));
    }

    private User findUser(String email) {

        return userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User account not found."));
    }

    private String generateOrderNumber() {

        String orderNumber;

        do {
            String date = LocalDate.now().format(
                    DateTimeFormatter.BASIC_ISO_DATE);

            String uniquePart = UUID.randomUUID()
                    .toString()
                    .substring(0, 8)
                    .toUpperCase();

            orderNumber = "SS-" + date + "-" + uniquePart;

        } while (orderRepository.existsByOrderNumber(orderNumber));

        return orderNumber;
    }

    private void restoreStock(Order order) {

        for (OrderItem item : order.getItems()) {

            Product product = item.getProduct();

            product.setStock(
                    product.getStock() + item.getQuantity());

            productRepository.save(product);
        }
    }

    private OrderResponse buildOrderResponse(Order order) {

        List<OrderItemResponse> items = order.getItems()
                .stream()
                .map(item -> new OrderItemResponse(
                        item.getId(),
                        item.getProduct().getId(),
                        item.getProductName(),
                        item.getImageUrl(),
                        item.getQuantity(),
                        item.getUnitPrice(),
                        item.getSubtotal()
                ))
                .toList();

        int totalItems = order.getItems()
                .stream()
                .mapToInt(OrderItem::getQuantity)
                .sum();

        return new OrderResponse(
                order.getId(),
                order.getOrderNumber(),
                order.getUser().getId(),
                items,
                totalItems,
                order.getTotalAmount(),
                order.getStatus(),
                order.getPaymentMethod(),
                order.getPaymentStatus(),
                order.getShippingAddress(),
                order.getShippingCity(),
                order.getShippingState(),
                order.getShippingCountry(),
                order.getShippingPostalCode(),
                order.getCreatedAt(),
                order.getUpdatedAt()
        );
    }
}
