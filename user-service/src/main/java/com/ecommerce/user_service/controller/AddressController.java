package com.ecommerce.user_service.controller;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ecommerce.user_service.dto.AddressDTO;
import com.ecommerce.user_service.model.Address;
import com.ecommerce.user_service.service.AddressService;
import com.ecommerce.user_service.util.SecurityUtils;

@RestController
@RequestMapping("/api/addresses")
public class AddressController {

  private final AddressService addressService;

  public AddressController(AddressService addressService) {
    this.addressService = addressService;
  }

  @GetMapping
  @PreAuthorize("hasRole('USER')")
  public List<AddressDTO> getUserAddresses() {
    String userId = SecurityUtils.getCurrentUserId();
    return addressService.getUserAddressesByUserId(userId);
  }

  @GetMapping("/{addressId}")
  @PreAuthorize("hasRole('ADMIN') or hasRole('USER')")
  public Address getAddress(@PathVariable Long addressId) {
    return addressService.getAddressById(addressId);
  }

  @PostMapping
  @PreAuthorize("hasRole('USER')")
  public AddressDTO addAddress(@RequestBody Address address) {
    String userId = SecurityUtils.getCurrentUserId();
    return addressService.addAddress(userId, address);
  }

  @PutMapping("/{addressId}")
  @PreAuthorize("hasRole('USER')")
  public AddressDTO updateAddress(
      @PathVariable Long addressId,
      @RequestBody AddressDTO updatedAddress) {
    return addressService.updateAddress(addressId, updatedAddress);
  }

  @DeleteMapping("/{addressId}")
  @PreAuthorize("hasRole('USER')")
  public void deleteAddress(@PathVariable Long addressId) {
    String userId = SecurityUtils.getCurrentUserId();
    addressService.deleteAddress(userId, addressId);
  }

  @PatchMapping("/{addressId}/set-default")
  @PreAuthorize("hasRole('USER')")
  public AddressDTO setDefaultAddress(@PathVariable Long addressId) {
    String userId = SecurityUtils.getCurrentUserId();
    return addressService.setDefaultAddress(userId, addressId);
  }
}
