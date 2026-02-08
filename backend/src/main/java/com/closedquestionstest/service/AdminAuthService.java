package com.closedquestionstest.service;

import com.closedquestionstest.config.AppProperties;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AdminAuthService {
  private final AppProperties properties;
  private final Map<String, Instant> tokens = new ConcurrentHashMap<>();

  public AdminAuthService(AppProperties properties) {
    this.properties = properties;
  }

  public String login(String username, String password) {
    String expectedUser = properties.getAdmin().getUsername();
    String expectedHash = properties.getAdmin().getPasswordHash();
    String actualHash = hash(password);
    if (!expectedUser.equals(username) || !expectedHash.equalsIgnoreCase(actualHash)) {
      throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials.");
    }
    String token = UUID.randomUUID().toString();
    tokens.put(token, Instant.now().plus(30, ChronoUnit.MINUTES));
    return token;
  }

  public void requireValidToken(String token) {
    if (!isTokenValid(token)) {
      throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Admin token is invalid or expired.");
    }
  }

  public boolean isTokenValid(String token) {
    if (token == null || token.isBlank()) {
      return false;
    }
    Instant expiry = tokens.get(token);
    if (expiry == null || expiry.isBefore(Instant.now())) {
      tokens.remove(token);
      return false;
    }
    return true;
  }

  private String hash(String value) {
    try {
      MessageDigest digest = MessageDigest.getInstance("SHA-256");
      byte[] hashed = digest.digest(value.getBytes(StandardCharsets.UTF_8));
      StringBuilder sb = new StringBuilder();
      for (byte b : hashed) {
        sb.append(String.format("%02x", b));
      }
      return sb.toString();
    } catch (Exception ex) {
      throw new IllegalStateException("Hashing failed.", ex);
    }
  }
}
