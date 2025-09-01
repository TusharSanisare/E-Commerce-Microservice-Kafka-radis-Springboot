package com.ecommerce.product_service.mapper;

import org.springframework.stereotype.Component;

import com.ecommerce.product_service.dto.ProductRequest;
import com.ecommerce.product_service.dto.ProductResponse;
import com.ecommerce.product_service.dto.SingleProductResponseDTO;
import com.ecommerce.product_service.model.Product;

@Component
public class ProductMapper {

  public Product toProduct(ProductRequest productRequest) {
    Product product = new Product();
    product.setName(productRequest.getName());
    product.setStockQuantity(productRequest.getStockQuantity());
    product.setPrice(productRequest.getPrice());
    product.setDescription(productRequest.getDescription());
    product.setImageUrl(productRequest.getImageUrl());
    product.setCategoryId(productRequest.getCategoryId());
    return product;
  }

  public ProductResponse toProductResponse(Product product) {
    ProductResponse productResponse = new ProductResponse();
    productResponse.setProductId(product.getProductId());
    productResponse.setName(product.getName());
    productResponse.setStockQuantity(product.getStockQuantity());
    productResponse.setPrice(product.getPrice());
    productResponse.setDescription(product.getDescription());
    productResponse.setImageUrl(product.getImageUrl());
    productResponse.setActive(product.isActive());
    productResponse.setCategoryId(product.getCategoryId());
    return productResponse;
  }

  public SingleProductResponseDTO toSingleProductResponse(Product product) {
    SingleProductResponseDTO singleProductResponseDTO = new SingleProductResponseDTO();
    singleProductResponseDTO.setProductId(product.getProductId());
    singleProductResponseDTO.setName(product.getName());
    singleProductResponseDTO.setStockQuantity(product.getStockQuantity());
    singleProductResponseDTO.setPrice(product.getPrice());
    singleProductResponseDTO.setDescription(product.getDescription());
    singleProductResponseDTO.setImageUrl(product.getImageUrl());
    singleProductResponseDTO.setActive(product.isActive());
    singleProductResponseDTO.setCreatedAt(product.getCreatedAt());
    singleProductResponseDTO.setUpdatedAt(product.getUpdatedAt());

    return singleProductResponseDTO;
  }

  public void updateProductFromRequest(ProductRequest productRequest, Product product) {
    // return null;
  }
}