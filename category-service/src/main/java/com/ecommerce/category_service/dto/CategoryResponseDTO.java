package com.ecommerce.category_service.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Data
public class CategoryResponseDTO {

  private Long id;
  private String name;
  private String description;
  private String imageUrl;
  private boolean active;
}