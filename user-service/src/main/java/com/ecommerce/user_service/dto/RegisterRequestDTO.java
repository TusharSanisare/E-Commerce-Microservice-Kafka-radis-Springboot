package com.ecommerce.user_service.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class RegisterRequestDTO {

  @NotBlank(message = "name is required")
  private String name;

  @NotBlank(message = "Email is required")
  private String email;

  @NotBlank(message = "password is required")
  private String password;

  @NotBlank(message = "phone is required")
  private String phone;

}
