package com.ecommerce.user_service.service;

import org.springframework.stereotype.Service;

import com.ecommerce.user_service.dto.RegisterRequestDTO;
import com.ecommerce.user_service.dto.UserDTO;
import com.ecommerce.user_service.model.User;
import com.ecommerce.user_service.repository.UserRepository;

import jakarta.transaction.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserService {

  private final UserRepository userRepository;
  private final KeycloakUserService keycloakUserService;

  public UserService(UserRepository userRepository, KeycloakUserService keycloakUserService) {
    this.userRepository = userRepository;
    this.keycloakUserService = keycloakUserService;
  }

  @Transactional
  public User registerUser(RegisterRequestDTO request) {
    String keycloakId = keycloakUserService.createUser(request.getEmail(), request.getPassword(), "USER");

    System.out.println("Keycloak ID: " + keycloakId);
    User user = new User();
    user.setKeycloakId(keycloakId);
    user.setName(request.getName());
    user.setEmail(request.getEmail());
    user.setPhone(request.getPhone());
    user.setRole("USER");
    userRepository.save(user);

    return userRepository.save(user);
  }

  public User findByEmail(String email) {
    return userRepository.findByEmail(email).get();
  }

  public User findById(Long userId) {
    return userRepository.findById(userId).orElseThrow(() -> new RuntimeException("User not found"));
  }

  public User findUserByKeycloakId(String userId) {
    return userRepository.findByKeycloakId(userId).orElseThrow(() -> new RuntimeException("User not found"));
  }

  public List<User> findByRole(String role) {
    return userRepository.findByRole(role);
  }

  public User updateUser(String userId, User updatedUser) {
    User existingUser = userRepository.findByKeycloakId(userId)
        .orElseThrow(() -> new RuntimeException("User not found"));

    if (updatedUser.getName() != null)
      existingUser.setName(updatedUser.getName());
    if (updatedUser.getEmail() != null)
      existingUser.setEmail(updatedUser.getEmail());

    return userRepository.save(existingUser);
  }

  public List<UserDTO> getAllUsers() {
    List<User> users = userRepository.findAll();
    return users.stream().map(UserDTO::new).collect(Collectors.toList());
  }

  public void deleteUser(String userId) {
    User user = userRepository.findByKeycloakId(userId).get();
    userRepository.delete(user);
  }
}
