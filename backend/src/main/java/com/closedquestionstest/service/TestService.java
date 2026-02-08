package com.closedquestionstest.service;

import com.closedquestionstest.api.dto.TestSummary;
import com.closedquestionstest.api.dto.TestUpsertRequest;
import com.closedquestionstest.domain.TestEntity;
import com.closedquestionstest.repository.TestRepository;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class TestService {
  private final TestRepository testRepository;
  private final ValidationService validationService;

  public TestService(TestRepository testRepository, ValidationService validationService) {
    this.testRepository = testRepository;
    this.validationService = validationService;
  }

  public List<TestSummary> listTests() {
    return testRepository.findAll().stream()
        .map(test -> new TestSummary(test.getId(), test.getName(), test.getPassCode(), test.getEmail()))
        .collect(Collectors.toList());
  }

  public TestEntity createTest(TestUpsertRequest request) {
    validationService.requireValidTestUpsert(request);
    if (testRepository.existsByPassCode(request.getPassCode())) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Pass code already exists.");
    }
    TestEntity entity = new TestEntity();
    entity.setName(request.getName().trim());
    entity.setPassCode(request.getPassCode().trim());
    entity.setEmail(request.getEmail().trim());
    return testRepository.save(entity);
  }

  public TestEntity updateTest(long id, TestUpsertRequest request) {
    validationService.requireValidTestUpsert(request);
    TestEntity entity = testRepository.findById(id)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Test not found."));
    if (!entity.getPassCode().equals(request.getPassCode())
        && testRepository.existsByPassCode(request.getPassCode())) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Pass code already exists.");
    }
    entity.setName(request.getName().trim());
    entity.setPassCode(request.getPassCode().trim());
    entity.setEmail(request.getEmail().trim());
    return testRepository.save(entity);
  }

  public void deleteTest(long id) {
    if (!testRepository.existsById(id)) {
      throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Test not found.");
    }
    testRepository.deleteById(id);
  }

  public TestEntity findByPassCode(String passCode) {
    return testRepository.findByPassCode(passCode)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Test not found."));
  }
}
