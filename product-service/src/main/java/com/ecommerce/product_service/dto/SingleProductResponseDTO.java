package com.ecommerce.product_service.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SingleProductResponseDTO {
  private Long productId;
  private String name;
  private String description;
  private BigDecimal price;
  private Integer stockQuantity;
  private String imageUrl;
  private boolean active;
  private LocalDateTime createdAt;
  private LocalDateTime updatedAt;
  private CategoryDto category;
}
