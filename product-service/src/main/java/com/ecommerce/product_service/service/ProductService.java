package com.ecommerce.product_service.service;

import com.ecommerce.product_service.dto.CategoryDto;
// import com.ecommerce.product_service.dto.CategoryDto;
import com.ecommerce.product_service.dto.ProductPagedResponse;
import com.ecommerce.product_service.dto.ProductRequest;
import com.ecommerce.product_service.dto.ProductResponse;
import com.ecommerce.product_service.dto.ProductUpdateRequestDTO;
import com.ecommerce.product_service.dto.SingleProductResponseDTO;
import com.ecommerce.product_service.exception.ResourceNotFoundException;
import com.ecommerce.product_service.mapper.ProductMapper;
import com.ecommerce.product_service.model.Product;
import com.ecommerce.product_service.repository.ProductRepository;
import lombok.extern.slf4j.Slf4j;
// import org.springframework.cache.annotation.CacheEvict;
// import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@Slf4j
public class ProductService {

  private final ProductRepository productRepository;
  private final ProductMapper productMapper;
  private final CategoryServiceClient categoryServiceClient;

  public ProductService(ProductRepository productRepository, ProductMapper productMapper,
      CategoryServiceClient categoryServiceClient) {
    this.productRepository = productRepository;
    this.productMapper = productMapper;
    this.categoryServiceClient = categoryServiceClient;
  }

  @Transactional
  public SingleProductResponseDTO createProduct(ProductRequest productRequest) {
    // Validating category exists or not
    if (!categoryServiceClient.validateCategory(productRequest.getCategoryId())) {
      throw new ResourceNotFoundException("Category not found with ID: " + productRequest.getCategoryId());
    }
    CategoryDto category = categoryServiceClient.getCategoryById(productRequest.getCategoryId());

    Product product = productMapper.toProduct(productRequest);
    Product savedProduct = productRepository.save(product);
    System.out.println(savedProduct.toString());

    SingleProductResponseDTO singleProductResponseDTO = productMapper.toSingleProductResponse(savedProduct);
    singleProductResponseDTO.setCategory(category);

    return singleProductResponseDTO;
  }

  // @Cacheable(value = "product-by-id", key = "#productId")
  @Transactional(readOnly = true)
  public SingleProductResponseDTO getProductById(Long productId) {

    Product product = productRepository.findById(productId)
        .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID: " + productId));

    CategoryDto category = categoryServiceClient.getCategoryById(product.getCategoryId());
    SingleProductResponseDTO singleProductResponseDTO = productMapper.toSingleProductResponse(product);
    singleProductResponseDTO.setCategory(category);

    return singleProductResponseDTO;
  }

  // @Cacheable(value = "products-by-category", key = "#categoryId + '-' + #page +
  // '-' + #size")
  @Transactional(readOnly = true)
  public ProductPagedResponse getProductsByCategory(Long categoryId, int page, int size) {
    // Validate category exists
    if (!categoryServiceClient.validateCategory(categoryId)) {
      throw new ResourceNotFoundException("Category not found with ID: " + categoryId);
    }

    Pageable pageable = PageRequest.of(page, size, Sort.by("name").ascending());
    Page<Product> productPage = productRepository.findByCategoryId(categoryId, pageable);

    return buildPagedResponse(productPage);
  }

  @Transactional(readOnly = true)
  public ProductPagedResponse getAllProducts(int page, int size) {
    Pageable pageable = PageRequest.of(page, size, Sort.by("name").ascending());
    Page<Product> productPage = productRepository.findByActiveTrue(pageable);
    return buildPagedResponse(productPage);
  }

  @Transactional(readOnly = true)
  public ProductPagedResponse searchProducts(String name, BigDecimal minPrice, BigDecimal maxPrice, int page,
      int size) {
    Pageable pageable = PageRequest.of(page, size, Sort.by("name").ascending());
    Page<Product> productPage = productRepository.searchProducts(name, minPrice, maxPrice, pageable);
    return buildPagedResponse(productPage);
  }

  // @CacheEvict(value = "product-by-id", key = "#productId")
  @Transactional
  public SingleProductResponseDTO updateProduct(Long productId, ProductUpdateRequestDTO productRequest) {
    Product existingProduct = productRepository.findById(productId)
        .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID: " + productId));

    if (productRequest.getCategoryId() != null) {
      if (!existingProduct.getCategoryId().equals(productRequest.getCategoryId())) {
        if (!categoryServiceClient.validateCategory(productRequest.getCategoryId())) {
          throw new ResourceNotFoundException("Category not found with ID: " + productRequest.getCategoryId());
        } else {
          existingProduct.setCategoryId(productRequest.getCategoryId());
        }
      }
    }

    if (productRequest.getDescription() != null)
      existingProduct.setDescription(productRequest.getDescription());
    if (productRequest.getImageUrl() != null)
      existingProduct.setImageUrl(productRequest.getImageUrl());
    if (productRequest.getName() != null)
      existingProduct.setName(productRequest.getName());
    if (productRequest.getPrice() != null)
      existingProduct.setPrice(productRequest.getPrice());
    if (productRequest.getStockQuantity() != null)
      existingProduct.setStockQuantity(productRequest.getStockQuantity());

    Product updatedProduct = productRepository.save(existingProduct);
    log.info("Product updated with ID: {}", productId);

    CategoryDto category = categoryServiceClient.getCategoryById(updatedProduct.getCategoryId());

    SingleProductResponseDTO singleProductResponseDTO = productMapper.toSingleProductResponse(updatedProduct);
    singleProductResponseDTO.setCategory(category);

    return singleProductResponseDTO;
  }

  // @CacheEvict(value = { "product-by-id", "products-by-category" }, allEntries =
  // true)
  @Transactional
  public void deleteProduct(Long productId) {
    Product product = productRepository.findById(productId)
        .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID: " + productId));

    product.setActive(false);
    productRepository.save(product);
    log.info("Product deactivated with ID: {}", productId);
  }

  @Transactional(readOnly = true)
  public List<ProductResponse> getProductsByIds(List<Long> productIds) {
    List<Product> products = productRepository.findAllByIdIn(productIds);
    return products.stream()
        .map(productMapper::toProductResponse)
        // .map(this::enrichWithCategory)
        .toList();
  }

  @Transactional
  public void reduceStock(Long productId, int quantity) {
    Product product = productRepository.findById(productId)
        .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID: " + productId));

    if (product.getStockQuantity() < quantity) {
      throw new IllegalArgumentException("Insufficient stock for product: " + productId);
    }

    product.setStockQuantity(product.getStockQuantity() - quantity);
    productRepository.save(product);
    log.info("Reduced stock for product ID: {} by quantity: {}", productId, quantity);
  }

  private ProductPagedResponse buildPagedResponse(Page<Product> productPage) {
    List<ProductResponse> productResponses = productPage.getContent().stream()
        .map(productMapper::toProductResponse)
        // .map(this::enrichWithCategory)
        .toList();

    return ProductPagedResponse.builder()
        .products(productResponses)
        .currentPage(productPage.getNumber())
        .totalPages(productPage.getTotalPages())
        .totalItems(productPage.getTotalElements())
        .hasNext(productPage.hasNext())
        .hasPrevious(productPage.hasPrevious())
        .build();
  }

  // private ProductResponse enrichWithCategory(ProductResponse productResponse) {
  // try {
  // CategoryDto category =
  // categoryServiceClient.getCategoryById(productResponse.getCategoryId());
  // productResponse.setCategory(category);
  // } catch (Exception e) {
  // log.error("Error fetching category details for categoryId: {}",
  // productResponse.getCategoryId(), e);
  // }
  // return productResponse;
  // }
}