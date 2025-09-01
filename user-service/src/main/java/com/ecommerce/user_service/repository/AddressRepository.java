package com.ecommerce.user_service.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.ecommerce.user_service.model.Address;
import com.ecommerce.user_service.model.User;

@Repository
public interface AddressRepository extends JpaRepository<Address, Long> {

  List<Address> findByUserId(Long userId);

  List<Address> findByUser(User user);

  @Query("SELECT a FROM Address a WHERE a.user.keycloakId = :keycloakId")
  List<Address> findByUserKeycloakId(String keycloakId);

  Optional<Address> findByIdAndUser(Long id, User user);

  int countByUser(User user);

  Optional<Address> findByUserAndIsDefault(User user, boolean isDefault);

  List<Address> findByUserAndIdNot(User user, Long addressId);
}
