package com.ecommerce.product_service.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ProductPagedResponse {
  private List<ProductResponse> products;
  private int currentPage;
  private int totalPages;
  private long totalItems;
  private boolean hasNext;
  private boolean hasPrevious;
}