package com.ecommerce.user_service.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AddressDTO {

  private Long id;

  private String street;

  private String city;

  private String state;

  private String postalCode;

  private String country;

  public AddressDTO(String street2, String city2, String state2, String postalCode2, String country2) {
    this.street = street2;
    this.city = city2;
    this.state = state2;
    this.postalCode = postalCode2;
    this.country = country2;
  }

}
