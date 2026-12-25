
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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import org.springframework.http.MediaType;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.times;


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



@Test
void addProduct_ShouldCreateProduct_WhenValidRequest() throws Exception {

    // Arrange
    ProductResponseDTO response = new ProductResponseDTO();

    response.setId(1L);
    response.setName("Laptop");
    response.setSku("LAP101");
    response.setDescription("Dell Laptop");
    response.setPrice(new BigDecimal("50000"));
    response.setQuantity(10);
    response.setCategory("Electronics");
    response.setActive(true);

    when(productService.addProduct(
            org.mockito.ArgumentMatchers.any(
                    com.inventory.product.dto.ProductRequestDTO.class)))
            .thenReturn(response);

    // Act & Assert
    mockMvc.perform(post("/api/products")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                    {
                      "name": "Laptop",
                      "sku": "LAP101",
                      "description": "Dell Laptop",
                      "price": 50000,
                      "quantity": 10,
                      "category": "Electronics",
                      "active": true
                    }
                    """))
            .andExpect(status().isCreated())
            .andExpect(header().exists("Location"))
            .andExpect(jsonPath("$.id").value(1))
            .andExpect(jsonPath("$.name").value("Laptop"))
            .andExpect(jsonPath("$.sku").value("LAP101"));
}



@Test
void updateProduct_ShouldUpdateProduct_WhenValidRequest() throws Exception {

    // Arrange
    ProductResponseDTO response = new ProductResponseDTO();

    response.setId(1L);
    response.setName("Dell Laptop");
    response.setSku("LAP101");
    response.setDescription("Updated Dell Laptop");
    response.setPrice(new BigDecimal("55000"));
    response.setQuantity(15);
    response.setCategory("Electronics");
    response.setActive(true);

    when(productService.updateProduct(
            org.mockito.ArgumentMatchers.eq(1L),
            org.mockito.ArgumentMatchers.any(
                    com.inventory.product.dto.ProductRequestDTO.class)))
            .thenReturn(response);

    // Act & Assert
    mockMvc.perform(put("/api/products/1")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                    {
                      "name": "Dell Laptop",
                      "sku": "LAP101",
                      "description": "Updated Dell Laptop",
                      "price": 55000,
                      "quantity": 15,
                      "category": "Electronics",
                      "active": true
                    }
                    """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(1))
            .andExpect(jsonPath("$.name").value("Dell Laptop"))
            .andExpect(jsonPath("$.sku").value("LAP101"))
            .andExpect(jsonPath("$.price").value(55000))
            .andExpect(jsonPath("$.quantity").value(15));
}


@Test
void deleteProduct_ShouldDeleteProductSuccessfully() throws Exception {

    // Arrange
    doNothing().when(productService).deleteProduct(1L);

    // Act & Assert
    mockMvc.perform(delete("/api/products/1"))
            .andExpect(status().isNoContent())
            .andExpect(content().string(""));

    // Verify service method was called once
    verify(productService, times(1)).deleteProduct(1L);
}


}
