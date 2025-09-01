package com.ecommerce.category_service.controller;

import com.ecommerce.category_service.dto.CategoryResponseDTO;
import com.ecommerce.category_service.dto.CategoryRequestDTO;
import com.ecommerce.category_service.service.CategoryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

  private final CategoryService categoryService;

  public CategoryController(CategoryService categoryService) {
    this.categoryService = categoryService;
  }

  @PostMapping
  public ResponseEntity<CategoryResponseDTO> createCategory(@Valid @RequestBody CategoryRequestDTO categoryRequestDTO) {
    CategoryResponseDTO createdCategory = categoryService.createCategory(categoryRequestDTO);
    return ResponseEntity.status(HttpStatus.CREATED).body(createdCategory);
  }

  @GetMapping
  public ResponseEntity<List<CategoryResponseDTO>> getAllCategories() {
    List<CategoryResponseDTO> categories = categoryService.getAllCategories();
    return ResponseEntity.ok(categories);
  }

  @GetMapping("/active")
  public ResponseEntity<List<CategoryResponseDTO>> getAllCategoriesActive() {
    List<CategoryResponseDTO> categories = categoryService.getAllActiveCategories();
    return ResponseEntity.ok(categories);
  }

  @GetMapping("/{id}")
  public ResponseEntity<CategoryResponseDTO> getCategoryById(@PathVariable Long id) {
    CategoryResponseDTO category = categoryService.getCategoryById(id);
    return ResponseEntity.ok(category);
  }

  @GetMapping("/{id}/exists")
  public ResponseEntity<Boolean> validateCategory(@PathVariable Long id) {
    Boolean existOrNot = categoryService.validateCategory(id);
    return ResponseEntity.ok(existOrNot);
  }

  @PutMapping("/{id}")
  public ResponseEntity<CategoryResponseDTO> updateCategory(
      @PathVariable Long id, @Valid @RequestBody CategoryRequestDTO categoryRequestDTO) {
    CategoryResponseDTO updatedCategory = categoryService.updateCategory(id, categoryRequestDTO);
    return ResponseEntity.ok(updatedCategory);
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> deleteCategory(@PathVariable Long id) {
    categoryService.deleteCategory(id);
    return ResponseEntity.noContent().build();
  }

}