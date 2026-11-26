
package com.shopsphere.cart;

import com.shopsphere.common.ApiResponse;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    // View logged-in user's cart
    @GetMapping
    public ResponseEntity<ApiResponse<CartResponse>> getCart(
            @AuthenticationPrincipal UserDetails userDetails) {

        CartResponse response =
                cartService.getCart(userDetails.getUsername());

        return ResponseEntity.ok(
                ApiResponse.success("Cart retrieved successfully", response)
        );
    }

    // Add product to cart
    @PostMapping("/items")
    public ResponseEntity<ApiResponse<CartResponse>> addItem(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody AddToCartRequest request) {

        CartResponse response = cartService.addItem(
                userDetails.getUsername(),
                request.getProductId(),
                request.getQuantity()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(
                ApiResponse.success("Product added to cart successfully", response)
        );
    }

    // Update cart item quantity
    @PutMapping("/items/{itemId}")
    public ResponseEntity<ApiResponse<CartResponse>> updateItem(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long itemId,
            @Valid @RequestBody UpdateCartItemRequest request) {

        CartResponse response = cartService.updateItem(
                userDetails.getUsername(),
                itemId,
                request.getQuantity()
        );

        return ResponseEntity.ok(
                ApiResponse.success("Cart item updated successfully", response)
        );
    }

    // Remove one item
    @DeleteMapping("/items/{itemId}")
    public ResponseEntity<ApiResponse<CartResponse>> removeItem(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long itemId) {

        CartResponse response = cartService.removeItem(
                userDetails.getUsername(),
                itemId
        );

        return ResponseEntity.ok(
                ApiResponse.success("Cart item removed successfully", response)
        );
    }

    // Clear entire cart
    @DeleteMapping
    public ResponseEntity<ApiResponse<CartResponse>> clearCart(
            @AuthenticationPrincipal UserDetails userDetails) {

        CartResponse response =
                cartService.clearCart(userDetails.getUsername());

        return ResponseEntity.ok(
                ApiResponse.success("Cart cleared successfully", response)
        );
    }
}
