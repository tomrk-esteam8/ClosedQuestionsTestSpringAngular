package com.closedquestionstest.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.closedquestionstest.domain.ResultEntity;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class ResultRepositoryIT {
  @Autowired
  private ResultRepository resultRepository;

  @BeforeEach
  void cleanup() {
    resultRepository.deleteAll();
  }

  @Test
  void findByTestIdOrderByIdDesc_returnsDescendingOrder() {
    ResultEntity first = baseResult(10L, "Test A");
    ResultEntity second = baseResult(10L, "Test A");

    resultRepository.saveAll(List.of(first, second));

    List<ResultEntity> result = resultRepository.findByTestIdOrderByIdDesc(10L);

    assertThat(result).hasSize(2);
    assertThat(result.get(0).getId()).isGreaterThan(result.get(1).getId());
  }

  private ResultEntity baseResult(Long testId, String testName) {
    ResultEntity entity = new ResultEntity();
    entity.setTestId(testId);
    entity.setTestName(testName);
    entity.setStudentFirstName("Jan");
    entity.setStudentLastName("Kowalski");
    entity.setClassName("3A");
    entity.setEmail("student@example.com");
    entity.setStartedAt(Instant.now().minusSeconds(120));
    entity.setFinishedAt(Instant.now());
    entity.setExternalIp("127.0.0.1");
    entity.setInternalIp("127.0.0.1");
    entity.setScore(1);
    entity.setMaxScore(1);
    entity.setPercent(BigDecimal.valueOf(100));
    return entity;
  }
}
