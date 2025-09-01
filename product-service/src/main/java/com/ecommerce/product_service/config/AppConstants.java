package com.ecommerce.product_service.config;

public class AppConstants {
  public static final String DEFAULT_PAGE_NUMBER = "0";
  public static final String DEFAULT_PAGE_SIZE = "20";
  public static final String DEFAULT_SORT_BY = "name";
  public static final String DEFAULT_SORT_DIRECTION = "asc";

  // Cache names
  public static final String CACHE_PRODUCT_BY_ID = "product-by-id";
  public static final String CACHE_PRODUCTS_BY_CATEGORY = "products-by-category";

  // Kafka topics
  public static final String KAFKA_TOPIC_PRODUCT_CREATED = "product-created";
  public static final String KAFKA_TOPIC_PRODUCT_UPDATED = "product-updated";
  public static final String KAFKA_TOPIC_PRODUCT_DELETED = "product-deleted";
}
