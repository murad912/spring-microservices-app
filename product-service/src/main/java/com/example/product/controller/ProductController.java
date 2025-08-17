package com.example.product.controller;

import com.example.product.dto.ProductDto;
import com.example.product.feign.UserClient;
import com.example.product.service.ProductService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@Slf4j
public class ProductController {

    @Autowired
    private ProductService productService;

    @Autowired
    private UserClient userClient; // Inject Feign client

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')") // Only ADMIN can create products
    public ResponseEntity<ProductDto> createProduct(@Valid @RequestBody ProductDto productDto) {
        log.info("Received request to create product: {}", productDto.getName());
        ProductDto createdProduct = productService.createProduct(productDto);
        return new ResponseEntity<>(createdProduct, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')") // Both USER and ADMIN can view a product
    public ResponseEntity<ProductDto> getProductById(@PathVariable Long id) {
        log.info("Received request to get product with ID: {}", id);
        ProductDto product = productService.getProductById(id);
        return ResponseEntity.ok(product);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')") // Both USER and ADMIN can view all products
    public ResponseEntity<List<ProductDto>> getAllProducts() {
        log.info("Received request to get all products.");
        List<ProductDto> products = productService.getAllProducts();
        return ResponseEntity.ok(products);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')") // Only ADMIN can update products
    public ResponseEntity<ProductDto> updateProduct(@PathVariable Long id, @Valid @RequestBody ProductDto productDto) {
        log.info("Received request to update product with ID: {}", id);
        ProductDto updatedProduct = productService.updateProduct(id, productDto);
        return ResponseEntity.ok(updatedProduct);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')") // Only ADMIN can delete products
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        log.info("Received request to delete product with ID: {}", id);
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }

    // --- Feign Client Demonstration Endpoints ---
    @GetMapping("/call-user-service-public")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')") // Example: any authenticated user can call this
    public ResponseEntity<String> callUserServicePublic() {
        log.info("Calling public endpoint on User Service via Feign.");
        String response = userClient.getPublicContentFromUserService();
        return ResponseEntity.ok("Response from User Service (Public): " + response);
    }

    @GetMapping("/call-user-service-user-protected")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')") // Only users with ROLE_USER or ROLE_ADMIN in Product Service can call this
    public ResponseEntity<String> callUserServiceUserProtected(@RequestHeader("Authorization") String authorizationHeader) {
        log.info("Calling user-protected endpoint on User Service via Feign, forwarding JWT.");
        // Forward the JWT token received by Product Service to User Service
        String response = userClient.getUserContentFromUserService(authorizationHeader);
        return ResponseEntity.ok("Response from User Service (User Protected): " + response);
    }

    @GetMapping("/call-user-service-admin-protected")
    @PreAuthorize("hasRole('ADMIN')") // Only users with ROLE_ADMIN in Product Service can call this
    public ResponseEntity<String> callUserServiceAdminProtected(@RequestHeader("Authorization") String authorizationHeader) {
        log.info("Calling admin-protected endpoint on User Service via Feign, forwarding JWT.");
        // Forward the JWT token received by Product Service to User Service
        String response = userClient.getAdminContentFromUserService(authorizationHeader);
        return ResponseEntity.ok("Response from User Service (Admin Protected): " + response);
    }
}