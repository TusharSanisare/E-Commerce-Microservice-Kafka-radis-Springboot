package com.ecommerce.category_service.dto;

import lombok.Data;

@Data
public class CategoryRequestDTO {

  private String name;

  private String description;

  private String imageUrl;

  private boolean isActive = true;

}