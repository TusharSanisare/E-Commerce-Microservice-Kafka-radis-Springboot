package com.ecommerce.product_service.service;

import com.ecommerce.product_service.dto.CategoryDto;
// import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
// import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

// @FeignClient(name = "category-service", url = "http://localhost:8081")
@FeignClient(name = "category-service")

public interface CategoryServiceClient {

  // @CircuitBreaker(name = "categoryService")
  // @Retry(name = "categoryService")
  @GetMapping("/api/categories/{categoryId}")
  CategoryDto getCategoryById(@PathVariable Long categoryId);

  // @CircuitBreaker(name = "categoryService")
  // @Retry(name = "categoryService")
  @GetMapping("/api/categories/{categoryId}/exists")
  boolean validateCategory(@PathVariable Long categoryId);
}