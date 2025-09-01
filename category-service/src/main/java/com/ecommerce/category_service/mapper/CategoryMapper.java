package com.ecommerce.category_service.mapper;

import com.ecommerce.category_service.dto.CategoryResponseDTO;
import com.ecommerce.category_service.model.Category;

import org.springframework.stereotype.Component;

import com.ecommerce.category_service.dto.CategoryRequestDTO;

@Component
public class CategoryMapper {

  public CategoryResponseDTO toCategoryResponseDTO(Category category) {
    CategoryResponseDTO categoryResponseDTO = new CategoryResponseDTO();
    categoryResponseDTO.setId(category.getId());
    categoryResponseDTO.setName(category.getName());
    categoryResponseDTO.setDescription(category.getDescription());
    categoryResponseDTO.setImageUrl(category.getImageUrl());
    categoryResponseDTO.setActive(category.isActive());
    return categoryResponseDTO;
  }

  public Category toCategoryEntity(CategoryRequestDTO categoryRequestDTO) {
    Category category = new Category();
    category.setName(categoryRequestDTO.getName());
    category.setDescription(categoryRequestDTO.getDescription());
    category.setImageUrl(categoryRequestDTO.getImageUrl());
    category.setActive(categoryRequestDTO.isActive());
    return category;
  }
}