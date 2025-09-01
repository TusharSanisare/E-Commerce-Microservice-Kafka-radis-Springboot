package com.ecommerce.product_service.repository;

import com.ecommerce.product_service.model.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

  Page<Product> findByCategoryId(Long categoryId, Pageable pageable);

  Page<Product> findByActiveTrue(Pageable pageable);

  @Query("SELECT p FROM Product p WHERE " +
      "(:name IS NULL OR p.name LIKE %:name%) AND " +
      "(:minPrice IS NULL OR p.price >= :minPrice) AND " +
      "(:maxPrice IS NULL OR p.price <= :maxPrice) AND " +
      "p.active = true")
  Page<Product> searchProducts(
      @Param("name") String name,
      @Param("minPrice") BigDecimal minPrice,
      @Param("maxPrice") BigDecimal maxPrice,
      Pageable pageable);

  @Query("SELECT p FROM Product p WHERE p.productId IN :productIds")
  List<Product> findAllByIdIn(@Param("productIds") List<Long> productIds);
}
