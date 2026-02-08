package com.closedquestionstest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.closedquestionstest.service.AdminAuthService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.web.server.ResponseStatusException;

@SpringBootTest
class AdminAuthServiceTest {
  @Autowired
  private AdminAuthService authService;

  @Test
  void logsInWithValidCredentials() {
    String token = authService.login("admin", "admin");
    assertThat(token).isNotBlank();
    assertThat(authService.isTokenValid(token)).isTrue();
  }

  @Test
  void rejectsInvalidCredentials() {
    assertThatThrownBy(() -> authService.login("admin", "wrong"))
        .isInstanceOf(ResponseStatusException.class);
  }

  @Test
  void requiresValidToken() {
    String token = authService.login("admin", "admin");
    authService.requireValidToken(token);
    assertThatThrownBy(() -> authService.requireValidToken("bad"))
        .isInstanceOf(ResponseStatusException.class);
  }
}
