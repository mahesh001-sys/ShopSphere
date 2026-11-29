
package com.shopsphere.cart;

import com.shopsphere.auth.User;
import com.shopsphere.auth.UserRepository;
import com.shopsphere.common.exception.ResourceNotFoundException;
import com.shopsphere.product.Product;
import com.shopsphere.product.ProductRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional
public class CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;

    public CartService(
            CartRepository cartRepository,
            CartItemRepository cartItemRepository,
            UserRepository userRepository,
            ProductRepository productRepository) {

        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
    }

    public CartResponse getCart(String email) {
        User user = findUser(email);
        Cart cart = getOrCreateCart(user);
        return buildCartResponse(cart);
    }

    public CartResponse addItem(
            String email, Long productId, Integer quantity) {

        User user = findUser(email);
        Cart cart = getOrCreateCart(user);

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Product not found with ID: " + productId));

        if (!Boolean.TRUE.equals(product.getActive())) {
            throw new IllegalArgumentException(
                    "This product is currently unavailable.");
        }

        if (quantity == null || quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be greater than zero.");
        }

        CartItem item = cart.getItems().stream()
                .filter(existing ->
                        existing.getProduct().getId().equals(productId))
                .findFirst()
                .orElse(null);

        int newQuantity = quantity;

        if (item != null) {
            newQuantity += item.getQuantity();
        }

        validateStock(product, newQuantity);

        if (item == null) {
            item = new CartItem();
            item.setProduct(product);
            item.setQuantity(newQuantity);
            item.setUnitPrice(product.getPrice());
            cart.addItem(item);
        } else {
            item.setQuantity(newQuantity);
            item.setUnitPrice(product.getPrice());
        }

        updateItemSubtotal(item);
        updateCartTotal(cart);

        return buildCartResponse(cartRepository.save(cart));
    }

    public CartResponse updateItem(
            String email, Long itemId, Integer quantity) {

        User user = findUser(email);

        CartItem item = cartItemRepository
                .findByIdAndCartUserId(itemId, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Cart item not found with ID: " + itemId));

        if (quantity == null || quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be greater than zero.");
        }

        validateStock(item.getProduct(), quantity);

        item.setQuantity(quantity);
        item.setUnitPrice(item.getProduct().getPrice());

        updateItemSubtotal(item);

        Cart cart = item.getCart();
        updateCartTotal(cart);

        cartRepository.save(cart);

        return buildCartResponse(cart);
    }

    public CartResponse removeItem(String email, Long itemId) {

        User user = findUser(email);

        CartItem item = cartItemRepository
                .findByIdAndCartUserId(itemId, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Cart item not found with ID: " + itemId));

        Cart cart = item.getCart();

        cart.removeItem(item);
        updateCartTotal(cart);

        return buildCartResponse(cartRepository.save(cart));
    }

    public CartResponse clearCart(String email) {

        User user = findUser(email);
        Cart cart = getOrCreateCart(user);

        cart.getItems().clear();
        cart.setTotalAmount(BigDecimal.ZERO);

        return buildCartResponse(cartRepository.save(cart));
    }

    private User findUser(String email) {
        return userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User account not found."));
    }

    private Cart getOrCreateCart(User user) {
        return cartRepository.findCartWithItemsByUserId(user.getId())
                .orElseGet(() -> {
                    Cart cart = new Cart();
                    cart.setUser(user);
                    cart.setTotalAmount(BigDecimal.ZERO);
                    return cartRepository.save(cart);
                });
    }

    private void validateStock(Product product, int quantity) {

        if (!Boolean.TRUE.equals(product.getActive())) {
            throw new IllegalArgumentException(
                    "This product is currently unavailable.");
        }

        if (quantity > product.getStock()) {
            throw new IllegalArgumentException(
                    "Insufficient stock. Available quantity: "
                            + product.getStock());
        }
    }

    private void updateItemSubtotal(CartItem item) {
        item.setSubtotal(
                item.getUnitPrice()
                        .multiply(BigDecimal.valueOf(item.getQuantity()))
        );
    }

    private void updateCartTotal(Cart cart) {
        BigDecimal total = cart.getItems().stream()
                .map(CartItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        cart.setTotalAmount(total);
    }

    private CartResponse buildCartResponse(Cart cart) {

        List<CartItemResponse> items = cart.getItems().stream()
                .map(item -> new CartItemResponse(
                        item.getId(),
                        item.getProduct().getId(),
                        item.getProduct().getName(),
                        item.getProduct().getImageUrl(),
                        item.getQuantity(),
                        item.getUnitPrice(),
                        item.getSubtotal()
                ))
                .toList();

        int totalItems = cart.getItems().stream()
                .mapToInt(CartItem::getQuantity)
                .sum();

        return new CartResponse(
                cart.getId(),
                cart.getUser().getId(),
                items,
                totalItems,
                cart.getTotalAmount()
        );
    }
}
