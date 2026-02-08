package com.closedquestionstest.api;

import com.closedquestionstest.api.dto.AdminLoginRequest;
import com.closedquestionstest.api.dto.AdminLoginResponse;
import com.closedquestionstest.service.AdminAuthService;
import com.closedquestionstest.service.ValidationService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
public class AdminAuthController {
  private final AdminAuthService authService;
  private final ValidationService validationService;

  public AdminAuthController(AdminAuthService authService, ValidationService validationService) {
    this.authService = authService;
    this.validationService = validationService;
  }

  @PostMapping("/login")
  public AdminLoginResponse login(@RequestBody AdminLoginRequest request) {
    validationService.requireValidAdminLogin(request);
    String token = authService.login(request.getUsername(), request.getPassword());
    return new AdminLoginResponse(token);
  }
}
