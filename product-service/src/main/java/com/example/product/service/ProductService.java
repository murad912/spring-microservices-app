package com.example.product.service;


import com.example.product.dto.ProductDto;
import com.example.product.entity.Product;
import com.example.product.repository.ProductRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class ProductService {

    @Autowired
    private ProductRepository productRepository;

    @Transactional
    public ProductDto createProduct(ProductDto productDto) {
        log.info("Creating new product: {}", productDto.getName());
        Product product = new Product();
        BeanUtils.copyProperties(productDto, product); // Copy properties from DTO to entity
        Product savedProduct = productRepository.save(product);
        log.info("Product created with ID: {}", savedProduct.getId());
        BeanUtils.copyProperties(savedProduct, productDto); // Copy back ID if needed
        return productDto;
    }

    @Cacheable(value = "products", key = "#id") // Cache individual products by ID
    public ProductDto getProductById(Long id) {
        log.info("Fetching product with ID: {}. (May be from cache)", id);
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Product not found with id: " + id));
        ProductDto productDto = new ProductDto();
        BeanUtils.copyProperties(product, productDto);
        return productDto;
    }

    @Cacheable(value = "products") // Cache all products (careful with large datasets)
    public List<ProductDto> getAllProducts() {
        log.info("Fetching all products. (May be from cache)");
        return productRepository.findAll().stream()
                .map(product -> {
                    ProductDto dto = new ProductDto();
                    BeanUtils.copyProperties(product, dto);
                    return dto;
                })
                .collect(Collectors.toList());
    }

    @Transactional
    @CachePut(value = "products", key = "#id") // Update cache after successful update
    public ProductDto updateProduct(Long id, ProductDto productDto) {
        log.info("Updating product with ID: {}", id);
        Product existingProduct = productRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Product not found with id: " + id));

        BeanUtils.copyProperties(productDto, existingProduct, "id"); // Copy, but ignore ID
        Product updatedProduct = productRepository.save(existingProduct);
        log.info("Product with ID {} updated successfully.", id);
        BeanUtils.copyProperties(updatedProduct, productDto); // Copy back updated properties
        return productDto;
    }

    @Transactional
    @CacheEvict(value = "products", key = "#id") // Evict individual product from cache
    public void deleteProduct(Long id) {
        log.info("Deleting product with ID: {}", id);
        if (!productRepository.existsById(id)) {
            throw new EntityNotFoundException("Product not found with id: " + id);
        }
        productRepository.deleteById(id);
        log.info("Product with ID {} deleted successfully.", id);
    }
}