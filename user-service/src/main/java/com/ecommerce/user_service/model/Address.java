package com.ecommerce.user_service.model;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Entity
@Data
public class Address {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @NotBlank(message = "Street is required")
  private String street;

  @NotBlank(message = "city is required")
  private String city;

  @NotBlank(message = "state is required")
  private String state;

  @NotBlank(message = "postalCode is required")
  private String postalCode;

  @NotBlank(message = "country is required")
  private String country;

  @ManyToOne
  @JoinColumn(name = "user_id", nullable = false)
  @JsonIgnore
  private User user;

  private boolean isDefault;
}
