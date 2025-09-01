package com.ecommerce.product_service.controller;

import com.ecommerce.product_service.dto.ProductPagedResponse;
import com.ecommerce.product_service.dto.ProductRequest;
import com.ecommerce.product_service.dto.ProductResponse;
import com.ecommerce.product_service.dto.ProductUpdateRequestDTO;
import com.ecommerce.product_service.dto.SingleProductResponseDTO;
import com.ecommerce.product_service.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
@Tag(name = "Product Management", description = "APIs for managing products")
public class ProductController {

  private final ProductService productService;

  @PostMapping
  @Operation(summary = "Create a new product")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "201", description = "Product created successfully"),
      @ApiResponse(responseCode = "400", description = "Invalid input"),
      @ApiResponse(responseCode = "404", description = "Category not found")
  })
  public ResponseEntity<SingleProductResponseDTO> createProduct(@Valid @RequestBody ProductRequest productRequest) {
    SingleProductResponseDTO productResponse = productService.createProduct(productRequest);
    return ResponseEntity.status(HttpStatus.CREATED).body(productResponse);
  }

  @GetMapping("/{productId}")
  @Operation(summary = "Get product by ID")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Product found"),
      @ApiResponse(responseCode = "404", description = "Product not found")
  })
  public ResponseEntity<SingleProductResponseDTO> getProductById(
      @Parameter(description = "ID of the product to be retrieved") @PathVariable Long productId) {
    SingleProductResponseDTO singleProductResponseDTO = productService.getProductById(productId);
    return ResponseEntity.ok(singleProductResponseDTO);
  }

  @GetMapping("/category/{categoryId}")
  @Operation(summary = "Get products by category ID")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Products found"),
      @ApiResponse(responseCode = "404", description = "Category not found")
  })
  public ResponseEntity<ProductPagedResponse> getProductsByCategory(
      @Parameter(description = "ID of the category") @PathVariable Long categoryId,
      @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
      @Parameter(description = "Number of items per page") @RequestParam(defaultValue = "20") int size) {
    ProductPagedResponse response = productService.getProductsByCategory(categoryId, page, size);
    return ResponseEntity.ok(response);
  }

  @GetMapping
  @Operation(summary = "Get all products with pagination")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Products found")
  })
  public ResponseEntity<ProductPagedResponse> getAllProducts(
      @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
      @Parameter(description = "Number of items per page") @RequestParam(defaultValue = "20") int size) {
    ProductPagedResponse response = productService.getAllProducts(page, size);
    return ResponseEntity.ok(response);
  }

  @GetMapping("/search")
  @Operation(summary = "Search products with filters")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Products found")
  })
  public ResponseEntity<ProductPagedResponse> searchProducts(
      @Parameter(description = "Product name (partial match)") @RequestParam(required = false) String name,
      @Parameter(description = "Minimum price") @RequestParam(required = false) BigDecimal minPrice,
      @Parameter(description = "Maximum price") @RequestParam(required = false) BigDecimal maxPrice,
      @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
      @Parameter(description = "Number of items per page") @RequestParam(defaultValue = "20") int size) {
    ProductPagedResponse response = productService.searchProducts(name, minPrice, maxPrice, page, size);
    return ResponseEntity.ok(response);
  }

  @PutMapping("/{productId}")
  @Operation(summary = "Update a product")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Product updated successfully"),
      @ApiResponse(responseCode = "400", description = "Invalid input"),
      @ApiResponse(responseCode = "404", description = "Product or category not found")
  })
  public ResponseEntity<SingleProductResponseDTO> updateProduct(
      @Parameter(description = "ID of the product to be updated") @PathVariable Long productId,
      @Valid @RequestBody ProductUpdateRequestDTO productUpdateRequestDTO) {
    SingleProductResponseDTO singleProductResponseDTO = productService.updateProduct(productId,
        productUpdateRequestDTO);
    return ResponseEntity.ok(singleProductResponseDTO);
  }

  @DeleteMapping("/{productId}")
  @Operation(summary = "Delete a product (soft delete)")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "204", description = "Product deleted successfully"),
      @ApiResponse(responseCode = "404", description = "Product not found")
  })
  public ResponseEntity<Void> deleteProduct(
      @Parameter(description = "ID of the product to be deleted") @PathVariable Long productId) {
    productService.deleteProduct(productId);
    return ResponseEntity.noContent().build();
  }

  @PostMapping("/batch")
  @Operation(summary = "Get multiple products by IDs")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Products found"),
      @ApiResponse(responseCode = "400", description = "Invalid input")
  })
  public ResponseEntity<List<ProductResponse>> getProductsByIds(
      @Parameter(description = "List of product IDs") @RequestBody List<Long> productIds) {
    List<ProductResponse> responses = productService.getProductsByIds(productIds);
    return ResponseEntity.ok(responses);
  }
}