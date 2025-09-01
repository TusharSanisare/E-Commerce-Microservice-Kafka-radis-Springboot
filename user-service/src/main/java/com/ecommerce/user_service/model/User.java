package com.ecommerce.user_service.model;

import lombok.Data;
import java.util.List;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity
@Data
@Table(name = "users")
public class User {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id; // Internal DB PK (fast joins, indexing)

  private String keycloakId; // External ID (from Keycloak)

  private String name;
  private String email;
  private String phone;
  private String role; // ROLE_ADMIN, ROLE_CUSTOMER, ROLE_SELLER

  @OneToMany(mappedBy = "user", orphanRemoval = true)
  private List<Address> addresses;

  private Long cartId;
  private List<Long> orders;
  private Long wishlistId;
}
