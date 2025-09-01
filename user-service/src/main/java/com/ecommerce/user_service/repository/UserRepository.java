package com.ecommerce.user_service.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ecommerce.user_service.model.User;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

  Optional<User> findByEmail(String email);

  List<User> findByRole(String role);

  Optional<User> findByName(String username);

  Optional<User> findByKeycloakId(String keycloakId);

  boolean existsByEmail(String email);
}
