package com.closedquestionstest.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.closedquestionstest.domain.TestEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class TestRepositoryIT {
  @Autowired
  private TestRepository testRepository;

  @BeforeEach
  void cleanup() {
    testRepository.deleteAll();
  }

  @Test
  void findByPassCode_returnsMatch() {
    TestEntity test = new TestEntity();
    test.setName("Sample Test");
    test.setPassCode("abc123");
    test.setEmail("teacher@example.com");
    testRepository.save(test);

    var result = testRepository.findByPassCode("abc123");

    assertThat(result).isPresent();
    assertThat(result.get().getName()).isEqualTo("Sample Test");
  }

  @Test
  void existsByPassCode_returnsTrueWhenPresent() {
    TestEntity test = new TestEntity();
    test.setName("Other Test");
    test.setPassCode("code-1");
    test.setEmail("mail@example.com");
    testRepository.save(test);

    assertThat(testRepository.existsByPassCode("code-1")).isTrue();
    assertThat(testRepository.existsByPassCode("missing")).isFalse();
  }
}
