package com.closedquestionstest.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.closedquestionstest.domain.QuestionEntity;
import com.closedquestionstest.domain.TestEntity;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class QuestionRepositoryIT {
  @Autowired
  private QuestionRepository questionRepository;

  @Autowired
  private TestRepository testRepository;

  @BeforeEach
  void cleanup() {
    questionRepository.deleteAll();
    testRepository.deleteAll();
  }

  @Test
  void findByTestIdOrderByIdAsc_returnsAscendingOrder() {
    TestEntity test = new TestEntity();
    test.setName("History");
    test.setPassCode("hist-1");
    test.setEmail("history@example.com");
    TestEntity savedTest = testRepository.save(test);

    QuestionEntity first = new QuestionEntity();
    first.setTest(savedTest);
    first.setText("Q1");
    first.setCorrectCount(1);

    QuestionEntity second = new QuestionEntity();
    second.setTest(savedTest);
    second.setText("Q2");
    second.setCorrectCount(1);

    questionRepository.saveAll(List.of(first, second));

    List<QuestionEntity> result = questionRepository.findByTestIdOrderByIdAsc(savedTest.getId());

    assertThat(result).hasSize(2);
    assertThat(result.get(0).getId()).isLessThan(result.get(1).getId());
  }

  @Test
  void findByTestIdOrderByIdDesc_returnsDescendingOrder() {
    TestEntity test = new TestEntity();
    test.setName("Math");
    test.setPassCode("math-1");
    test.setEmail("math@example.com");
    TestEntity savedTest = testRepository.save(test);

    QuestionEntity first = new QuestionEntity();
    first.setTest(savedTest);
    first.setText("Q1");
    first.setCorrectCount(1);

    QuestionEntity second = new QuestionEntity();
    second.setTest(savedTest);
    second.setText("Q2");
    second.setCorrectCount(1);

    questionRepository.saveAll(List.of(first, second));

    List<QuestionEntity> result = questionRepository.findByTestIdOrderByIdDesc(savedTest.getId());

    assertThat(result).hasSize(2);
    assertThat(result.get(0).getId()).isGreaterThan(result.get(1).getId());
  }
}
