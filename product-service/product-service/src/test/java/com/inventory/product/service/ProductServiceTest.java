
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
import java.util.Arrays;
import java.util.List;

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
    

@Test
void getAllProducts_ShouldReturnProductList() {

    // Arrange: Create two sample products
    Product product1 = new Product();
    product1.setId(1L);
    product1.setName("Laptop");
    product1.setSku("LAP101");
    product1.setPrice(new BigDecimal("50000"));
    product1.setQuantity(10);
    product1.setCategory("Electronics");
    product1.setActive(true);

    Product product2 = new Product();
    product2.setId(2L);
    product2.setName("Mobile");
    product2.setSku("MOB101");
    product2.setPrice(new BigDecimal("20000"));
    product2.setQuantity(20);
    product2.setCategory("Electronics");
    product2.setActive(true);

    // Mock repository response
    when(productRepository.findAll())
            .thenReturn(Arrays.asList(product1, product2));

    // Act: Call the service method
    List<ProductResponseDTO> response =
            productService.getAllProducts();

    // Assert: Verify the result
    assertNotNull(response);
    assertEquals(2, response.size());

    assertEquals("Laptop", response.get(0).getName());
    assertEquals("Mobile", response.get(1).getName());

    verify(productRepository, times(1)).findAll();
}



@Test
void getProductById_ShouldReturnProduct_WhenProductExists() {

    // Arrange
    Product product = new Product();

    product.setId(1L);
    product.setName("Laptop");
    product.setSku("LAP101");
    product.setDescription("Dell Laptop");
    product.setPrice(new BigDecimal("50000"));
    product.setQuantity(10);
    product.setCategory("Electronics");
    product.setActive(true);

    // Mock repository response
    when(productRepository.findById(1L))
            .thenReturn(Optional.of(product));

    // Act
    ProductResponseDTO response =
            productService.getProductById(1L);

    // Assert
    assertNotNull(response);
    assertEquals(1L, response.getId());
    assertEquals("Laptop", response.getName());
    assertEquals("LAP101", response.getSku());
    assertEquals(new BigDecimal("50000"), response.getPrice());
    assertEquals(10, response.getQuantity());

    verify(productRepository, times(1)).findById(1L);
}


@Test
void updateProduct_ShouldUpdateProduct_WhenProductExists() {

    // Arrange: Existing product
    Product existingProduct = new Product();
    existingProduct.setId(1L);
    existingProduct.setName("Laptop");
    existingProduct.setSku("LAP101");
    existingProduct.setDescription("Old Laptop");
    existingProduct.setPrice(new BigDecimal("50000"));
    existingProduct.setQuantity(10);
    existingProduct.setCategory("Electronics");
    existingProduct.setActive(true);

    // New product details
    ProductRequestDTO dto = createProductRequest();
    dto.setName("Dell Laptop");
    dto.setSku("LAP101");
    dto.setDescription("Updated Dell Laptop");
    dto.setPrice(new BigDecimal("55000"));
    dto.setQuantity(15);

    // Mock repository
    when(productRepository.findById(1L))
            .thenReturn(Optional.of(existingProduct));

    when(productRepository.existsBySkuAndIdNot("LAP101", 1L))
            .thenReturn(false);

    when(productRepository.save(any(Product.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

    // Act
    ProductResponseDTO response =
            productService.updateProduct(1L, dto);

    // Assert
    assertNotNull(response);
    assertEquals(1L, response.getId());
    assertEquals("Dell Laptop", response.getName());
    assertEquals("LAP101", response.getSku());
    assertEquals(new BigDecimal("55000"), response.getPrice());
    assertEquals(15, response.getQuantity());
    assertEquals("Updated Dell Laptop", response.getDescription());

    verify(productRepository, times(1)).findById(1L);
    verify(productRepository, times(1)).save(any(Product.class));
}


@Test
void updateProduct_ShouldThrowException_WhenSkuAlreadyExists() {

    // Arrange: Existing product
    Product existingProduct = new Product();
    existingProduct.setId(1L);
    existingProduct.setName("Laptop");
    existingProduct.setSku("LAP101");
    existingProduct.setPrice(new BigDecimal("50000"));
    existingProduct.setQuantity(10);
    existingProduct.setCategory("Electronics");

    // New update request with another product's SKU
    ProductRequestDTO dto = createProductRequest();
    dto.setSku("MOB101");

    // Mock repository responses
    when(productRepository.findById(1L))
            .thenReturn(Optional.of(existingProduct));

    when(productRepository.existsBySkuAndIdNot("MOB101", 1L))
            .thenReturn(true);

    // Act & Assert
    assertThrows(
            DuplicateSkuException.class,
            () -> productService.updateProduct(1L, dto)
    );

    // Verify that product was not saved
    verify(productRepository, never()).save(any(Product.class));
}


@Test
void updateProduct_ShouldThrowException_WhenProductDoesNotExist() {

    // Arrange
    ProductRequestDTO dto = createProductRequest();

    // Mock repository: Product ID 99 does not exist
    when(productRepository.findById(99L))
            .thenReturn(Optional.empty());

    // Act & Assert
    assertThrows(
            ProductNotFoundException.class,
            () -> productService.updateProduct(99L, dto)
    );

    // Verify that save was never called
    verify(productRepository, never()).save(any(Product.class));
}


@Test
void deleteProduct_ShouldDeleteProduct_WhenProductExists() {

    // Arrange
    Product product = new Product();
    product.setId(1L);
    product.setName("Laptop");
    product.setSku("LAP101");
    product.setPrice(new BigDecimal("50000"));
    product.setQuantity(10);
    product.setCategory("Electronics");

    // Mock repository response
    when(productRepository.findById(1L))
            .thenReturn(Optional.of(product));

    // Act
    productService.deleteProduct(1L);

    // Assert
    verify(productRepository, times(1)).findById(1L);
    verify(productRepository, times(1)).delete(product);
}


@Test
void deleteProduct_ShouldThrowException_WhenProductDoesNotExist() {

    // Arrange
    when(productRepository.findById(99L))
            .thenReturn(Optional.empty());

    // Act & Assert
    assertThrows(
            ProductNotFoundException.class,
            () -> productService.deleteProduct(99L)
    );

    // Verify delete was never called
    verify(productRepository, never())
            .delete(any(Product.class));
}


}
