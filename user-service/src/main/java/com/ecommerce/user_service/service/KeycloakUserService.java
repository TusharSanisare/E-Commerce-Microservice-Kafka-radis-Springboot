package com.ecommerce.user_service.service;

import java.util.Collections;
import java.util.Map;

import org.keycloak.OAuth2Constants;
import org.keycloak.admin.client.CreatedResponseUtil;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.KeycloakBuilder;
import org.keycloak.representations.idm.CredentialRepresentation;
import org.keycloak.representations.idm.RoleRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import com.ecommerce.user_service.dto.LoginRequest;

import jakarta.ws.rs.core.Response;

@Service
public class KeycloakUserService {

  @Value("${keycloak.server-url}")
  private String serverUrl;

  @Value("${keycloak.realm}")
  private String appRealm;

  @Value("${keycloak.client-id}")
  private String clientId;

  @Value("${keycloak.client-secret}")
  private String clientSecret;

  @Value("${keycloak.admin-realm}")
  private String adminRealm;

  @Value("${keycloak.admin-client-id}")
  private String adminClientId;

  @Value("${keycloak.admin-username}")
  private String adminUsername;

  @Value("${keycloak.admin-password}")
  private String adminPassword;

  private Keycloak getAdminInstance() {
    return KeycloakBuilder.builder()
        .serverUrl(serverUrl)
        .realm(adminRealm)
        .grantType(OAuth2Constants.PASSWORD)
        .clientId(adminClientId)
        .username(adminUsername)
        .password(adminPassword)
        .build();
  }

  public String createUser(String email, String password, String role) {
    Keycloak keycloak = getAdminInstance();

    UserRepresentation user = new UserRepresentation();
    user.setUsername(email);
    user.setEmail(email);
    user.setEnabled(true);
    user.setEmailVerified(true);
    user.setRequiredActions(Collections.emptyList());

    Response response = keycloak.realm(appRealm).users().create(user);

    try {
      if (response.getStatus() != 201) {
        String error = response.readEntity(String.class);
        throw new RuntimeException("Failed to create user: " + error);
      }

      String userId = CreatedResponseUtil.getCreatedId(response);

      CredentialRepresentation credential = new CredentialRepresentation();
      credential.setTemporary(false);
      credential.setType(CredentialRepresentation.PASSWORD);
      credential.setValue(password);
      keycloak.realm(appRealm).users().get(userId).resetPassword(credential);

      RoleRepresentation roleRep = keycloak.realm(appRealm)
          .roles()
          .get(role)
          .toRepresentation();

      keycloak.realm(appRealm)
          .users()
          .get(userId)
          .roles()
          .realmLevel()
          .add(Collections.singletonList(roleRep));

      return userId;
    } finally {
      response.close();
    }
  }

  public ResponseEntity<?> login(LoginRequest request) {
    String tokenUrl = serverUrl + "/realms/" + appRealm + "/protocol/openid-connect/token";

    RestTemplate restTemplate = new RestTemplate();
    MultiValueMap<String, String> formData = new LinkedMultiValueMap<>();
    formData.add("grant_type", "password");
    formData.add("client_id", clientId);
    formData.add("client_secret", clientSecret);
    formData.add("username", request.getEmail());
    formData.add("password", request.getPassword());

    HttpHeaders headers = new HttpHeaders();
    headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

    HttpEntity<MultiValueMap<String, String>> entity = new HttpEntity<>(formData, headers);
    ResponseEntity<Map> response = restTemplate.postForEntity(tokenUrl, entity, Map.class);
    return response;
  }

  public ResponseEntity<?> refresh(Map<String, String> body) {
    String tokenUrl = serverUrl + "/realms/" + appRealm + "/protocol/openid-connect/token";

    RestTemplate restTemplate = new RestTemplate();
    MultiValueMap<String, String> formData = new LinkedMultiValueMap<>();
    formData.add("grant_type", "refresh_token");
    formData.add("client_id", clientId);
    formData.add("client_secret", clientSecret);
    formData.add("refresh_token", body.get("refresh_token"));

    HttpHeaders headers = new HttpHeaders();
    headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

    HttpEntity<MultiValueMap<String, String>> entity = new HttpEntity<>(formData, headers);
    ResponseEntity<Map> response = restTemplate.postForEntity(tokenUrl, entity, Map.class);
    return response;
  }
}
