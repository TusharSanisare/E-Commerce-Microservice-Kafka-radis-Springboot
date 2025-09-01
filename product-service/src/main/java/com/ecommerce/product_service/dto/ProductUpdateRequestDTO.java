package com.ecommerce.product_service.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ProductUpdateRequestDTO {

  @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
  private String name;

  @Size(max = 500, message = "Description cannot exceed 500 characters")
  private String description;

  @DecimalMin(value = "0.01", message = "Price must be greater than 0")
  private BigDecimal price;

  @Min(value = 0, message = "Stock quantity cannot be negative")
  private Integer stockQuantity;

  private String imageUrl;

  private Long categoryId;
}