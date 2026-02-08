package com.closedquestionstest.api;

import com.closedquestionstest.api.dto.ResultDetails;
import com.closedquestionstest.api.dto.ResultSummary;
import com.closedquestionstest.service.AdminAuthService;
import com.closedquestionstest.service.ResultService;
import java.util.List;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/results")
public class AdminResultsController {
  private final AdminAuthService authService;
  private final ResultService resultService;

  public AdminResultsController(AdminAuthService authService, ResultService resultService) {
    this.authService = authService;
    this.resultService = resultService;
  }

  @GetMapping
  public List<ResultSummary> list(
      @RequestHeader("X-Admin-Token") String token,
      @RequestParam(value = "testId", required = false) Long testId) {
    authService.requireValidToken(token);
    return resultService.listResults(testId);
  }

  @GetMapping("/{id}")
  public ResultDetails get(@RequestHeader("X-Admin-Token") String token, @PathVariable long id) {
    authService.requireValidToken(token);
    return resultService.getResult(id);
  }

  @DeleteMapping("/{id}")
  public void delete(@RequestHeader("X-Admin-Token") String token, @PathVariable long id) {
    authService.requireValidToken(token);
    resultService.deleteResult(id);
  }
}
