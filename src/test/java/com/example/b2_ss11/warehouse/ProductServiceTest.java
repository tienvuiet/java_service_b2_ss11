package com.example.b2_ss11.warehouse;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProductServiceTest {

    @Mock
    private ProductService.ProductRepository productRepository;

    private ProductService productService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        productService = new ProductService(productRepository);
    }

    // 1. Happy path - thêm hàng
    @Test
    void shouldAddStockSuccessfully() {
        ProductService.Product product =
                new ProductService.Product("P001", 10);

        when(productRepository.findById("P001"))
                .thenReturn(Optional.of(product));

        int result = productService.updateStock("P001", 5);

        assertThat(result).isEqualTo(15);
        assertThat(product.getStockQuantity()).isEqualTo(15);
    }

    // 2. Happy path - trừ hàng hợp lệ
    @Test
    void shouldSubtractStockSuccessfully() {
        ProductService.Product product =
                new ProductService.Product("P001", 20);

        when(productRepository.findById("P001"))
                .thenReturn(Optional.of(product));

        int result = productService.updateStock("P001", -8);

        assertThat(result).isEqualTo(12);
        assertThat(product.getStockQuantity()).isEqualTo(12);
    }

    // 3. Trừ vượt tồn kho
    @Test
    void shouldThrowExceptionWhenStockBecomesNegative() {
        ProductService.Product product =
                new ProductService.Product("P001", 5);

        when(productRepository.findById("P001"))
                .thenReturn(Optional.of(product));

        assertThatThrownBy(() ->
                productService.updateStock("P001", -10))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("negative");
    }

    // 4. Product không tồn tại
    @Test
    void shouldThrowExceptionWhenProductNotFound() {
        when(productRepository.findById("P999"))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() ->
                productService.updateStock("P999", 5))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Product not found");
    }

    // 5. Kiểm tra save được gọi
    @Test
    void shouldCallSaveAfterUpdatingStock() {
        ProductService.Product product =
                new ProductService.Product("P001", 10);

        when(productRepository.findById("P001"))
                .thenReturn(Optional.of(product));

        productService.updateStock("P001", 5);

        verify(productRepository, times(1))
                .save(product);
    }
}