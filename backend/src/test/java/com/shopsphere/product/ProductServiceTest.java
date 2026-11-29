
package com.shopsphere.product;

import com.shopsphere.common.exception.ResourceNotFoundException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProductServiceTest {

    private ProductRepository productRepository;
    private ProductService productService;

    @BeforeEach
    void setUp() {
        productRepository = mock(ProductRepository.class);
        productService = new ProductService(productRepository);
    }

    private Product createSampleProduct() {
        Product product = new Product();
        product.setId(1L);
        product.setName("Samsung S25");
        product.setDescription("Samsung smartphone");
        product.setPrice(new BigDecimal("79999.00"));
        product.setStock(10);
        product.setImageUrl("https://example.com/samsung.jpg");
        product.setActive(true);
        return product;
    }

    @Test
    void createProductShouldSaveProductWithNullId() {
        Product product = createSampleProduct();

        when(productRepository.save(any(Product.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Product result = productService.createProduct(product);

        assertNull(result.getId());
        assertEquals("Samsung S25", result.getName());

        verify(productRepository).save(product);
    }

    @Test
    void getAllProductsShouldReturnAllProducts() {
        List<Product> products = List.of(createSampleProduct());

        when(productRepository.findAll()).thenReturn(products);

        List<Product> result = productService.getAllProducts();

        assertEquals(1, result.size());
        assertEquals("Samsung S25", result.get(0).getName());

        verify(productRepository).findAll();
    }

    @Test
    void getActiveProductsShouldReturnActiveProducts() {
        List<Product> products = List.of(createSampleProduct());

        when(productRepository.findByActiveTrue()).thenReturn(products);

        List<Product> result = productService.getActiveProducts();

        assertEquals(1, result.size());
        assertTrue(result.get(0).getActive());

        verify(productRepository).findByActiveTrue();
    }

    @Test
    void getProductByIdShouldReturnProductWhenFound() {
        Product product = createSampleProduct();

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        Product result = productService.getProductById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Samsung S25", result.getName());

        verify(productRepository).findById(1L);
    }

    @Test
    void getProductByIdShouldThrowExceptionWhenNotFound() {
        when(productRepository.findById(99L))
                .thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> productService.getProductById(99L)
        );

        assertEquals("Product not found with ID: 99", exception.getMessage());

        verify(productRepository).findById(99L);
    }

    @Test
    void searchProductsShouldReturnMatchingActiveProducts() {
        List<Product> products = List.of(createSampleProduct());

        when(productRepository
                .findByActiveTrueAndNameContainingIgnoreCase("Samsung"))
                .thenReturn(products);

        List<Product> result = productService.searchProducts("Samsung");

        assertEquals(1, result.size());
        assertEquals("Samsung S25", result.get(0).getName());

        verify(productRepository)
                .findByActiveTrueAndNameContainingIgnoreCase("Samsung");
    }

    @Test
    void updateProductShouldUpdateExistingProduct() {
        Product existingProduct = createSampleProduct();

        Product updatedProduct = new Product();
        updatedProduct.setName("Samsung S25 Ultra");
        updatedProduct.setDescription("Updated smartphone");
        updatedProduct.setPrice(new BigDecimal("99999.00"));
        updatedProduct.setStock(15);
        updatedProduct.setImageUrl("https://example.com/updated.jpg");
        updatedProduct.setActive(false);

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(existingProduct));

        when(productRepository.save(existingProduct))
                .thenReturn(existingProduct);

        Product result = productService.updateProduct(1L, updatedProduct);

        assertEquals("Samsung S25 Ultra", result.getName());
        assertEquals("Updated smartphone", result.getDescription());
        assertEquals(new BigDecimal("99999.00"), result.getPrice());
        assertEquals(15, result.getStock());
        assertEquals("https://example.com/updated.jpg", result.getImageUrl());
        assertFalse(result.getActive());

        verify(productRepository).findById(1L);
        verify(productRepository).save(existingProduct);
    }

    @Test
    void deleteProductShouldDeleteExistingProduct() {
        Product product = createSampleProduct();

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        productService.deleteProduct(1L);

        verify(productRepository).findById(1L);
        verify(productRepository).delete(product);
    }
}
