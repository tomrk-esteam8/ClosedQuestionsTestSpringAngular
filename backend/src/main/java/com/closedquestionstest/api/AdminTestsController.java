package com.closedquestionstest.api;

import com.closedquestionstest.api.dto.TestSummary;
import com.closedquestionstest.api.dto.TestUpsertRequest;
import com.closedquestionstest.domain.TestEntity;
import com.closedquestionstest.service.AdminAuthService;
import com.closedquestionstest.service.TestService;
import java.util.List;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/tests")
public class AdminTestsController {
  private final AdminAuthService authService;
  private final TestService testService;

  public AdminTestsController(AdminAuthService authService, TestService testService) {
    this.authService = authService;
    this.testService = testService;
  }

  @GetMapping
  public List<TestSummary> list(@RequestHeader("X-Admin-Token") String token) {
    authService.requireValidToken(token);
    return testService.listTests();
  }

  @PostMapping
  public TestEntity create(@RequestHeader("X-Admin-Token") String token, @RequestBody TestUpsertRequest request) {
    authService.requireValidToken(token);
    return testService.createTest(request);
  }

  @PutMapping("/{id}")
  public TestEntity update(
      @RequestHeader("X-Admin-Token") String token,
      @PathVariable long id,
      @RequestBody TestUpsertRequest request) {
    authService.requireValidToken(token);
    return testService.updateTest(id, request);
  }

  @DeleteMapping("/{id}")
  public void delete(@RequestHeader("X-Admin-Token") String token, @PathVariable long id) {
    authService.requireValidToken(token);
    testService.deleteTest(id);
  }
}
