// package com.ecommerce.product_service.service;

// import com.ecommerce.product_service.dto.ProductEvent;
// import com.ecommerce.product_service.dto.ProductResponse;
// import com.fasterxml.jackson.core.JsonProcessingException;
// import com.fasterxml.jackson.databind.ObjectMapper;
// import lombok.extern.slf4j.Slf4j;
// import org.springframework.kafka.core.KafkaTemplate;
// import org.springframework.stereotype.Service;

// import java.time.LocalDateTime;
// import java.util.UUID;

// @Service
// @Slf4j
// public class ProductEventProducer {

// private final KafkaTemplate<String, String> kafkaTemplate;
// private final ObjectMapper objectMapper;

// public ProductEventProducer(KafkaTemplate<String, String> kafkaTemplate,
// ObjectMapper objectMapper) {
// this.kafkaTemplate = kafkaTemplate;
// this.objectMapper = objectMapper;
// }

// public void sendProductCreatedEvent(ProductResponse productResponse) {
// ProductEvent event = ProductEvent.builder()
// .eventId(UUID.randomUUID().toString())
// .eventType("PRODUCT_CREATED")
// .productId(productResponse.getProductId().toString())
// .productData(productResponse)
// .timestamp(LocalDateTime.now().toString())
// .build();

// sendEvent(event, "product-created");
// }

// public void sendProductUpdatedEvent(ProductResponse productResponse) {
// ProductEvent event = ProductEvent.builder()
// .eventId(UUID.randomUUID().toString())
// .eventType("PRODUCT_UPDATED")
// .productId(productResponse.getProductId().toString())
// .productData(productResponse)
// .timestamp(LocalDateTime.now().toString())
// .build();

// sendEvent(event, "product-updated");
// }

// public void sendProductDeletedEvent(UUID productId) {
// ProductEvent event = ProductEvent.builder()
// .eventId(UUID.randomUUID().toString())
// .eventType("PRODUCT_DELETED")
// .productId(productId.toString())
// .timestamp(LocalDateTime.now().toString())
// .build();

// sendEvent(event, "product-deleted");
// }

// private void sendEvent(ProductEvent event, String topic) {
// try {
// String payload = objectMapper.writeValueAsString(event);
// kafkaTemplate.send(topic, event.getProductId(), payload);
// log.info("Sent {} event for product ID: {}", event.getEventType(),
// event.getProductId());
// } catch (JsonProcessingException e) {
// log.error("Error serializing product event: {}", e.getMessage());
// }
// }

// // uouoo
// }
