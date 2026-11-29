
package com.shopsphere.cart;

import com.shopsphere.auth.Role;
import com.shopsphere.auth.User;
import com.shopsphere.auth.UserRepository;
import com.shopsphere.common.exception.ResourceNotFoundException;
import com.shopsphere.product.Product;
import com.shopsphere.product.ProductRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CartServiceTest {

    @Mock
    private CartRepository cartRepository;

    @Mock
    private CartItemRepository cartItemRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private CartService cartService;

    private User user;
    private Product product;
    private Cart cart;
    private CartItem cartItem;

    private static final String EMAIL = "mahesh@example.com";

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setFullName("Mahesh Kumar");
        user.setEmail(EMAIL);
        user.setPassword("encoded-password");
        user.setRole(Role.CUSTOMER);
        user.setActive(true);

        product = new Product();
        product.setId(10L);
        product.setName("Samsung S25");
        product.setPrice(new BigDecimal("79999.00"));
        product.setStock(10);
        product.setImageUrl("samsung.jpg");
        product.setActive(true);

        cart = new Cart();
        cart.setId(100L);
        cart.setUser(user);
        cart.setTotalAmount(BigDecimal.ZERO);

        cartItem = new CartItem();
        cartItem.setId(1000L);
        cartItem.setProduct(product);
        cartItem.setQuantity(2);
        cartItem.setUnitPrice(product.getPrice());
        cartItem.setSubtotal(new BigDecimal("159998.00"));

        cart.addItem(cartItem);
        cart.setTotalAmount(new BigDecimal("159998.00"));
    }

    private void mockExistingUserAndCart() {
        when(userRepository.findByEmailIgnoreCase(EMAIL))
                .thenReturn(Optional.of(user));

        when(cartRepository.findCartWithItemsByUserId(1L))
                .thenReturn(Optional.of(cart));
    }

    @Test
    void getCartShouldReturnExistingCart() {
        mockExistingUserAndCart();

        CartResponse result = cartService.getCart(EMAIL);

        assertNotNull(result);
        assertEquals(100L, result.getCartId());
        assertEquals(1L, result.getUserId());
        assertEquals(2, result.getTotalItems());
        assertEquals(new BigDecimal("159998.00"), result.getTotalAmount());
        assertEquals(1, result.getItems().size());
    }

    @Test
    void getCartShouldCreateCartWhenNoneExists() {
        when(userRepository.findByEmailIgnoreCase(EMAIL))
                .thenReturn(Optional.of(user));

        when(cartRepository.findCartWithItemsByUserId(1L))
                .thenReturn(Optional.empty());

        when(cartRepository.save(any(Cart.class)))
                .thenAnswer(invocation -> {
                    Cart saved = invocation.getArgument(0);
                    saved.setId(101L);
                    return saved;
                });

        CartResponse result = cartService.getCart(EMAIL);

        assertEquals(101L, result.getCartId());
        assertEquals(0, result.getTotalItems());
        assertEquals(BigDecimal.ZERO, result.getTotalAmount());

        verify(cartRepository).save(any(Cart.class));
    }

    @Test
    void getCartShouldThrowWhenUserDoesNotExist() {
        when(userRepository.findByEmailIgnoreCase(EMAIL))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> cartService.getCart(EMAIL));

        verify(cartRepository, never()).save(any(Cart.class));
    }

    @Test
    void addItemShouldAddNewProductToCart() {
        mockExistingUserAndCart();

        // Start with an empty cart to test adding a new item.
        cart.getItems().clear();
        cart.setTotalAmount(BigDecimal.ZERO);

        when(productRepository.findById(10L))
                .thenReturn(Optional.of(product));

        when(cartRepository.save(any(Cart.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CartResponse result = cartService.addItem(EMAIL, 10L, 3);

        assertEquals(3, result.getTotalItems());
        assertEquals(new BigDecimal("239997.00"), result.getTotalAmount());
        assertEquals(1, result.getItems().size());
        assertEquals(new BigDecimal("239997.00"),
                result.getItems().get(0).getSubtotal());

        verify(cartRepository).save(cart);
    }

    @Test
    void addItemShouldIncreaseExistingProductQuantity() {
        mockExistingUserAndCart();

        when(productRepository.findById(10L))
                .thenReturn(Optional.of(product));

        when(cartRepository.save(any(Cart.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CartResponse result = cartService.addItem(EMAIL, 10L, 3);

        assertEquals(5, result.getTotalItems());
        assertEquals(new BigDecimal("399995.00"), result.getTotalAmount());
        assertEquals(1, result.getItems().size());
    }

    @Test
    void addItemShouldThrowWhenProductDoesNotExist() {
        mockExistingUserAndCart();

        when(productRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> cartService.addItem(EMAIL, 99L, 1));
    }

    @Test
    void addItemShouldRejectInactiveProduct() {
        mockExistingUserAndCart();
        product.setActive(false);

        when(productRepository.findById(10L))
                .thenReturn(Optional.of(product));

        assertThrows(IllegalArgumentException.class,
                () -> cartService.addItem(EMAIL, 10L, 1));
    }

    @Test
    void addItemShouldRejectNullOrInvalidQuantity() {
        mockExistingUserAndCart();

        when(productRepository.findById(10L))
                .thenReturn(Optional.of(product));

        assertThrows(IllegalArgumentException.class,
                () -> cartService.addItem(EMAIL, 10L, 0));

        assertThrows(IllegalArgumentException.class,
                () -> cartService.addItem(EMAIL, 10L, null));

        verify(cartRepository, never()).save(any(Cart.class));
    }

    @Test
    void addItemShouldRejectQuantityExceedingStock() {
        mockExistingUserAndCart();

        when(productRepository.findById(10L))
                .thenReturn(Optional.of(product));

        assertThrows(IllegalArgumentException.class,
                () -> cartService.addItem(EMAIL, 10L, 11));

        verify(cartRepository, never()).save(any(Cart.class));
    }

    @Test
    void updateItemShouldUpdateQuantityAndSubtotal() {
        when(userRepository.findByEmailIgnoreCase(EMAIL))
                .thenReturn(Optional.of(user));

        when(cartItemRepository.findByIdAndCartUserId(1000L, 1L))
                .thenReturn(Optional.of(cartItem));

        when(cartRepository.save(any(Cart.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CartResponse result = cartService.updateItem(EMAIL, 1000L, 4);

        assertEquals(4, result.getTotalItems());
        assertEquals(new BigDecimal("319996.00"), result.getTotalAmount());
        assertEquals(new BigDecimal("319996.00"),
                result.getItems().get(0).getSubtotal());

        verify(cartRepository).save(cart);
    }

    @Test
    void updateItemShouldRejectInvalidQuantity() {
        when(userRepository.findByEmailIgnoreCase(EMAIL))
                .thenReturn(Optional.of(user));

        when(cartItemRepository.findByIdAndCartUserId(1000L, 1L))
                .thenReturn(Optional.of(cartItem));

        assertThrows(IllegalArgumentException.class,
                () -> cartService.updateItem(EMAIL, 1000L, 0));

        verify(cartRepository, never()).save(any(Cart.class));
    }

    @Test
    void updateItemShouldRejectQuantityExceedingStock() {
        when(userRepository.findByEmailIgnoreCase(EMAIL))
                .thenReturn(Optional.of(user));

        when(cartItemRepository.findByIdAndCartUserId(1000L, 1L))
                .thenReturn(Optional.of(cartItem));

        assertThrows(IllegalArgumentException.class,
                () -> cartService.updateItem(EMAIL, 1000L, 11));

        verify(cartRepository, never()).save(any(Cart.class));
    }

    @Test
    void updateItemShouldThrowWhenItemDoesNotBelongToUser() {
        when(userRepository.findByEmailIgnoreCase(EMAIL))
                .thenReturn(Optional.of(user));

        when(cartItemRepository.findByIdAndCartUserId(999L, 1L))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> cartService.updateItem(EMAIL, 999L, 1));
    }

    @Test
    void removeItemShouldRemoveItemAndUpdateTotal() {
        // No cart lookup is needed: the item already references its cart.
        when(userRepository.findByEmailIgnoreCase(EMAIL))
                .thenReturn(Optional.of(user));

        when(cartItemRepository.findByIdAndCartUserId(1000L, 1L))
                .thenReturn(Optional.of(cartItem));

        when(cartRepository.save(any(Cart.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CartResponse result = cartService.removeItem(EMAIL, 1000L);

        assertTrue(result.getItems().isEmpty());
        assertEquals(0, result.getTotalItems());
        assertEquals(BigDecimal.ZERO, result.getTotalAmount());

        verify(cartRepository).save(cart);
    }

    @Test
    void removeItemShouldThrowWhenItemDoesNotExist() {
        when(userRepository.findByEmailIgnoreCase(EMAIL))
                .thenReturn(Optional.of(user));

        when(cartItemRepository.findByIdAndCartUserId(999L, 1L))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> cartService.removeItem(EMAIL, 999L));
    }

    @Test
    void clearCartShouldRemoveAllItemsAndResetTotal() {
        mockExistingUserAndCart();

        when(cartRepository.save(any(Cart.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CartResponse result = cartService.clearCart(EMAIL);

        assertTrue(result.getItems().isEmpty());
        assertEquals(0, result.getTotalItems());
        assertEquals(BigDecimal.ZERO, result.getTotalAmount());

        verify(cartRepository).save(cart);
    }

    @Test
    void clearCartShouldCreateCartWhenNoneExists() {
        when(userRepository.findByEmailIgnoreCase(EMAIL))
                .thenReturn(Optional.of(user));

        when(cartRepository.findCartWithItemsByUserId(1L))
                .thenReturn(Optional.empty());

        when(cartRepository.save(any(Cart.class)))
                .thenAnswer(invocation -> {
                    Cart saved = invocation.getArgument(0);
                    saved.setId(101L);
                    return saved;
                });

        CartResponse result = cartService.clearCart(EMAIL);

        assertEquals(101L, result.getCartId());
        assertEquals(0, result.getTotalItems());
        assertEquals(BigDecimal.ZERO, result.getTotalAmount());

        verify(cartRepository, times(2)).save(any(Cart.class));
    }
}
