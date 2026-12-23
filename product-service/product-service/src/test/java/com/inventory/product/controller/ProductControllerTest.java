
package com.inventory.product.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.inventory.product.dto.ProductResponseDTO;
import com.inventory.product.service.ProductService;

@WebMvcTest(ProductController.class)
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductService productService;

    @Test
    void getAllProducts_ShouldReturnProductList() throws Exception {

        // Arrange: Create sample response DTOs
        ProductResponseDTO product1 = new ProductResponseDTO();
        product1.setId(1L);
        product1.setName("Laptop");
        product1.setSku("LAP101");
        product1.setPrice(new BigDecimal("50000"));
        product1.setQuantity(10);
        product1.setCategory("Electronics");

        ProductResponseDTO product2 = new ProductResponseDTO();
        product2.setId(2L);
        product2.setName("Mobile");
        product2.setSku("MOB101");
        product2.setPrice(new BigDecimal("20000"));
        product2.setQuantity(20);
        product2.setCategory("Electronics");

        when(productService.getAllProducts())
                .thenReturn(List.of(product1, product2));

        // Act & Assert
        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("Laptop"))
                .andExpect(jsonPath("$[1].name").value("Mobile"));
    }
    

@Test
void getProductById_ShouldReturnProduct_WhenProductExists() throws Exception {

    // Arrange
    ProductResponseDTO product = new ProductResponseDTO();

    product.setId(1L);
    product.setName("Laptop");
    product.setSku("LAP101");
    product.setDescription("Dell Laptop");
    product.setPrice(new BigDecimal("50000"));
    product.setQuantity(10);
    product.setCategory("Electronics");
    product.setActive(true);

    when(productService.getProductById(1L))
            .thenReturn(product);

    // Act & Assert
    mockMvc.perform(get("/api/products/1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(1))
            .andExpect(jsonPath("$.name").value("Laptop"))
            .andExpect(jsonPath("$.sku").value("LAP101"))
            .andExpect(jsonPath("$.price").value(50000))
            .andExpect(jsonPath("$.quantity").value(10));
}

}
