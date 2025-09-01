package com.ecommerce.category_service.service;

import com.ecommerce.category_service.dto.CategoryResponseDTO;
import com.ecommerce.category_service.dto.CategoryRequestDTO;
import com.ecommerce.category_service.exception.CategoryNotFoundException;
import com.ecommerce.category_service.mapper.CategoryMapper;
import com.ecommerce.category_service.model.Category;
import com.ecommerce.category_service.repository.CategoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CategoryService {

  private final CategoryRepository categoryRepository;
  private final CategoryMapper categoryMapper;

  public CategoryService(CategoryRepository categoryRepository, CategoryMapper categoryMapper) {
    this.categoryRepository = categoryRepository;
    this.categoryMapper = categoryMapper;
  }

  @Transactional
  public CategoryResponseDTO createCategory(CategoryRequestDTO categoryRequestDTO) {
    Category category = categoryMapper.toCategoryEntity(categoryRequestDTO);
    Category savedCategory = categoryRepository.save(category);
    return categoryMapper.toCategoryResponseDTO(savedCategory);
  }

  @Transactional(readOnly = true)
  public List<CategoryResponseDTO> getAllCategories() {
    return categoryRepository.findAll().stream()
        .map(categoryMapper::toCategoryResponseDTO)
        .collect(Collectors.toList());
  }

  @Transactional(readOnly = true)
  public List<CategoryResponseDTO> getAllActiveCategories() {
    return categoryRepository.findAllActiveRootCategories().stream()
        .map(categoryMapper::toCategoryResponseDTO)
        .collect(Collectors.toList());
  }

  @Transactional(readOnly = true)
  public CategoryResponseDTO getCategoryById(Long id) {
    Category category = categoryRepository.findById(id)
        .orElseThrow(() -> new CategoryNotFoundException("Category not found with id: " + id));
    return categoryMapper.toCategoryResponseDTO(category);
  }

  @Transactional
  public CategoryResponseDTO updateCategory(Long id, CategoryRequestDTO categoryRequestDTO) {
    Category existingCategory = categoryRepository.findById(id)
        .orElseThrow(() -> new CategoryNotFoundException("Category not found with id: " + id));

    if (categoryRequestDTO.getName() != null)
      existingCategory.setName(categoryRequestDTO.getName());

    if (categoryRequestDTO.getDescription() != null)
      existingCategory.setDescription(categoryRequestDTO.getDescription());

    if (categoryRequestDTO.getImageUrl() != null)
      existingCategory.setImageUrl(categoryRequestDTO.getImageUrl());

    if (categoryRequestDTO.isActive() != existingCategory.isActive())
      existingCategory.setActive(categoryRequestDTO.isActive());

    Category updatedCategory = categoryRepository.save(existingCategory);
    return categoryMapper.toCategoryResponseDTO(updatedCategory);
  }

  @Transactional
  public void deleteCategory(Long id) {
    Category category = categoryRepository.findById(id)
        .orElseThrow(() -> new CategoryNotFoundException("Category not found with id: " + id));

    categoryRepository.delete(category);
  }

  public Boolean validateCategory(Long id) {
    Boolean existOrNot = categoryRepository.existsById(id);
    return existOrNot;
  }

}