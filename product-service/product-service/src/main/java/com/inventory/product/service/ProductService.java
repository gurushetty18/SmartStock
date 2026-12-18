
package com.inventory.product.service;


import java.util.List;

import org.springframework.stereotype.Service;

import com.inventory.product.dto.ProductRequestDTO;
import com.inventory.product.dto.ProductResponseDTO;
import com.inventory.product.entity.Product;
import com.inventory.product.exception.DuplicateSkuException;
import com.inventory.product.exception.ProductNotFoundException;
import com.inventory.product.repository.ProductRepository;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    // Convert Entity to Response DTO
    private ProductResponseDTO convertToDTO(Product product) {

        ProductResponseDTO dto = new ProductResponseDTO();

        dto.setId(product.getId());
        dto.setName(product.getName());
        dto.setSku(product.getSku());
        dto.setDescription(product.getDescription());
        dto.setPrice(product.getPrice());
        dto.setQuantity(product.getQuantity());
        dto.setCategory(product.getCategory());
        dto.setActive(product.isActive());

        return dto;
    }

    // Convert Request DTO to Entity
    private Product convertToEntity(ProductRequestDTO dto) {

        Product product = new Product();

        product.setName(dto.getName());
        product.setSku(dto.getSku());
        product.setDescription(dto.getDescription());
        product.setPrice(dto.getPrice());
        product.setQuantity(dto.getQuantity());
        product.setCategory(dto.getCategory());
        product.setActive(dto.isActive());

        return product;
    }

    // Add Product
    public ProductResponseDTO addProduct(ProductRequestDTO dto) {

    	if (productRepository.existsBySku(dto.getSku())) {
    	    throw new DuplicateSkuException(
    	        "Product SKU already exists: " + dto.getSku()
    	    );
    	}

        Product product = convertToEntity(dto);

        return convertToDTO(productRepository.save(product));
    }

    // Get All Products
    public List<ProductResponseDTO> getAllProducts() {

        return productRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    // Get Product By ID

public ProductResponseDTO getProductById(Long id) {

    Product product = productRepository.findById(id)
            .orElseThrow(() ->
                    new ProductNotFoundException(
                            "Product not found with ID: " + id
                    )
            );

    return convertToDTO(product);
}


    // Update Product

public ProductResponseDTO updateProduct(
        Long id, ProductRequestDTO dto) {

    // Check whether the product exists
    Product existingProduct = productRepository.findById(id)
            .orElseThrow(() -> new ProductNotFoundException(
                    "Product not found with ID: " + id));

    // Check whether another product already uses this SKU
    if (productRepository.existsBySkuAndIdNot(dto.getSku(), id)) {
        throw new DuplicateSkuException(
                "Product SKU already exists: " + dto.getSku());
    }

    // Update product details
    existingProduct.setName(dto.getName());
    existingProduct.setSku(dto.getSku());
    existingProduct.setDescription(dto.getDescription());
    existingProduct.setPrice(dto.getPrice());
    existingProduct.setQuantity(dto.getQuantity());
    existingProduct.setCategory(dto.getCategory());
    existingProduct.setActive(dto.isActive());

    // Save and return updated product
    return convertToDTO(productRepository.save(existingProduct));
}


    // Delete Product
    public void deleteProduct(Long id) {

        Product product = productRepository.findById(id)
                .orElseThrow(() ->
                        new ProductNotFoundException(
                                "Product not found with ID: " + id
                        )
                );

        productRepository.delete(product);
    }
}
