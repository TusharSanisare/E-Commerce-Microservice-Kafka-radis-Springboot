package com.ecommerce.user_service.dto;

import com.ecommerce.user_service.model.User;

import lombok.Data;

@Data
public class UserDTO {
  private String id;
  private String name;
  private String email;
  private String role;

  public UserDTO() {
  }

  public UserDTO(User user) {
    this.id = user.getKeycloakId();
    this.name = user.getName();
    this.email = user.getEmail();
    this.role = user.getRole();
  }

}