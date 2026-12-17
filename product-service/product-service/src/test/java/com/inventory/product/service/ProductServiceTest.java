
package com.inventory.product.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.inventory.product.dto.ProductRequestDTO;
import com.inventory.product.dto.ProductResponseDTO;
import com.inventory.product.entity.Product;
import com.inventory.product.exception.DuplicateSkuException;
import com.inventory.product.exception.ProductNotFoundException;
import com.inventory.product.repository.ProductRepository;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    // Creates sample product request
    private ProductRequestDTO createProductRequest() {

        ProductRequestDTO dto = new ProductRequestDTO();

        dto.setName("Laptop");
        dto.setSku("LAP101");
        dto.setDescription("Dell Laptop");
        dto.setPrice(new BigDecimal("50000"));
        dto.setQuantity(10);
        dto.setCategory("Electronics");
        dto.setActive(true);

        return dto;
    }

    // Test 1: Successfully add a product
    @Test
    void addProduct_ShouldReturnProduct_WhenSkuIsUnique() {

        ProductRequestDTO dto = createProductRequest();

        when(productRepository.existsBySku("LAP101"))
                .thenReturn(false);

        when(productRepository.save(any(Product.class)))
                .thenAnswer(invocation -> {
                    Product product = invocation.getArgument(0);
                    product.setId(1L);
                    return product;
                });

        ProductResponseDTO response = productService.addProduct(dto);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("Laptop", response.getName());

        verify(productRepository, times(1)).save(any(Product.class));
    }

    // Test 2: Reject duplicate SKU
    @Test
    void addProduct_ShouldThrowException_WhenSkuAlreadyExists() {

        ProductRequestDTO dto = createProductRequest();

        when(productRepository.existsBySku("LAP101"))
                .thenReturn(true);

        assertThrows(
                DuplicateSkuException.class,
                () -> productService.addProduct(dto)
        );

        verify(productRepository, never()).save(any(Product.class));
    }

    // Test 3: Product not found
    @Test
    void getProductById_ShouldThrowException_WhenProductDoesNotExist() {

        when(productRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                ProductNotFoundException.class,
                () -> productService.getProductById(99L)
        );
    }
}
