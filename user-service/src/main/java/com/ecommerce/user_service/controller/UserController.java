package com.ecommerce.user_service.controller;

import com.ecommerce.user_service.dto.LoginRequest;
import com.ecommerce.user_service.dto.RegisterRequestDTO;
import com.ecommerce.user_service.dto.UserDTO;
import com.ecommerce.user_service.model.User;
import com.ecommerce.user_service.service.KeycloakUserService;
import com.ecommerce.user_service.service.UserService;
import com.ecommerce.user_service.util.SecurityUtils;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {

  private final UserService userService;

  private final KeycloakUserService keycloakUserService;

  public UserController(UserService userService, KeycloakUserService keycloakUserService) {
    this.userService = userService;
    this.keycloakUserService = keycloakUserService;
  }

  @PostMapping("/register")
  public ResponseEntity<User> registerUser(@RequestBody RegisterRequestDTO registerRequestDTO) {
    User createdUser = userService.registerUser(registerRequestDTO);
    return ResponseEntity.status(201).body(createdUser);
  }

  @PostMapping("/login")
  public ResponseEntity<?> login(@RequestBody LoginRequest request) {
    ResponseEntity<?> response = keycloakUserService.login(request);
    return ResponseEntity.ok(response.getBody());
  }

  @PostMapping("/refresh-token")
  public ResponseEntity<?> refresh(@RequestBody Map<String, String> body) {
    ResponseEntity<?> response = keycloakUserService.refresh(body);
    return ResponseEntity.ok(response.getBody());
  }

  @GetMapping("/my-profile")
  @PreAuthorize("hasRole('USER')")
  public ResponseEntity<User> getUserByToken() {
    String userId = SecurityUtils.getCurrentUserId();
    User user = userService.findUserByKeycloakId(userId);
    if (user == null) {
      return ResponseEntity.notFound().build();
    }
    return ResponseEntity.ok(user);
  }

  @GetMapping("/{userId}")
  @PreAuthorize("hasRole('ADMIN')")
  public ResponseEntity<User> getUserById(@PathVariable String userId) {
    User user = userService.findUserByKeycloakId(userId);
    if (user == null) {
      return ResponseEntity.notFound().build();
    }
    return ResponseEntity.ok(user);
  }

  @GetMapping("/email/{email}")
  @PreAuthorize("hasRole('ADMIN')")
  public ResponseEntity<User> getUserByEmail(@PathVariable String email) {
    User user = userService.findByEmail(email);
    return ResponseEntity.ok(user);
  }

  @GetMapping("/role/{role}")
  @PreAuthorize("hasRole('ADMIN')")
  public ResponseEntity<List<User>> getUsersByRole(@PathVariable String role) {
    List<User> users = userService.findByRole(role);
    return ResponseEntity.ok(users);
  }

  @GetMapping("/all-users")
  @PreAuthorize("hasRole('ADMIN')")
  public ResponseEntity<List<UserDTO>> getAllUsers() {
    List<UserDTO> users = userService.getAllUsers();
    return ResponseEntity.ok(users);
  }

}