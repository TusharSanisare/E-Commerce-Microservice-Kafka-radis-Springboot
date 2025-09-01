package com.ecommerce.user_service.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ecommerce.user_service.dto.AddressDTO;
import com.ecommerce.user_service.exception.ResourceNotFoundException;
import com.ecommerce.user_service.model.Address;
import com.ecommerce.user_service.model.User;
import com.ecommerce.user_service.repository.AddressRepository;
import com.ecommerce.user_service.repository.UserRepository;

@Service
public class AddressService {

  private final AddressRepository addressRepo;
  private final UserRepository userRepo;

  public AddressService(AddressRepository addressRepo, UserRepository userRepo) {
    this.addressRepo = addressRepo;
    this.userRepo = userRepo;
  }

  public List<AddressDTO> getUserAddressesByUserId(String keycloakId) {
    List<Address> addresses = addressRepo.findByUserKeycloakId(keycloakId);
    return addresses.stream()
        .map(address -> new AddressDTO(
            address.getId(),
            address.getStreet(),
            address.getCity(),
            address.getState(),
            address.getPostalCode(),
            address.getCountry()))
        .collect(Collectors.toList());
  }

  public Address getAddressById(Long addressId) {
    return addressRepo.findById(addressId)
        .orElseThrow(() -> new ResourceNotFoundException("Address not found with id: " + addressId));
  }

  public AddressDTO addAddress(String keycloakId, Address address) {
    User user = userRepo.findByKeycloakId(keycloakId)
        .orElseThrow(() -> new ResourceNotFoundException("user not found with id: " + keycloakId));

    address.setUser(user);

    if (addressRepo.countByUser(user) == 0) {
      address.setDefault(true);
    }

    Address savedAddress = addressRepo.save(address);
    return new AddressDTO(
        savedAddress.getId(),
        savedAddress.getStreet(),
        savedAddress.getCity(),
        savedAddress.getState(),
        savedAddress.getPostalCode(),
        savedAddress.getCountry());
  }

  public AddressDTO updateAddress(Long addressId, AddressDTO updatedAddress) {
    Address existingAddress = addressRepo.findById(addressId)
        .orElseThrow(() -> new ResourceNotFoundException("Address not found with id: " + addressId));

    // Update fields (excluding user and default status)
    if (updatedAddress.getStreet() != null && !updatedAddress.getStreet().isEmpty())
      existingAddress.setStreet(updatedAddress.getStreet());
    if (updatedAddress.getCity() != null && !updatedAddress.getCity().isEmpty())
      existingAddress.setCity(updatedAddress.getCity());
    if (updatedAddress.getState() != null && !updatedAddress.getState().isEmpty())
      existingAddress.setState(updatedAddress.getState());
    if (updatedAddress.getPostalCode() != null && !updatedAddress.getPostalCode().isEmpty())
      existingAddress.setPostalCode(updatedAddress.getPostalCode());
    if (updatedAddress.getCountry() != null && !updatedAddress.getCountry().isEmpty())
      existingAddress.setCountry(updatedAddress.getCountry());

    Address savedAddress = addressRepo.save(existingAddress);
    return new AddressDTO(
        savedAddress.getId(),
        savedAddress.getStreet(),
        savedAddress.getCity(),
        savedAddress.getState(),
        savedAddress.getPostalCode(),
        savedAddress.getCountry());
  }

  @Transactional
  public void deleteAddress(String keycloakId, Long addressId) {
    User user = userRepo.findByKeycloakId(keycloakId)
        .orElseThrow(() -> new ResourceNotFoundException("user not found with id: " + keycloakId));

    Address address = addressRepo.findById(addressId)
        .orElseThrow(() -> new ResourceNotFoundException("Address not found with id: " + addressId));

    if (address.isDefault()) {
      List<Address> otherAddresses = addressRepo.findByUserAndIdNot(user, addressId);
      if (!otherAddresses.isEmpty()) {
        Address newDefault = otherAddresses.get(0);
        newDefault.setDefault(true);
        addressRepo.save(newDefault);
      }
    }

    addressRepo.delete(address);
  }

  @Transactional
  public AddressDTO setDefaultAddress(String keycloakId, Long addressId) {
    User user = userRepo.findByKeycloakId(keycloakId)
        .orElseThrow(() -> new ResourceNotFoundException("user not found with id: " + keycloakId));

    Address newDefault = addressRepo.findByIdAndUser(addressId, user)
        .orElseThrow(() -> new ResourceNotFoundException("Address not found"));

    // Reset old default
    addressRepo.findByUserAndIsDefault(user, true)
        .ifPresent(oldDefault -> {
          oldDefault.setDefault(false);
          addressRepo.save(oldDefault);
        });

    newDefault.setDefault(true);

    addressRepo.save(newDefault);
    return new AddressDTO(
        newDefault.getId(),
        newDefault.getStreet(),
        newDefault.getCity(),
        newDefault.getState(),
        newDefault.getPostalCode(),
        newDefault.getCountry());
  }

}