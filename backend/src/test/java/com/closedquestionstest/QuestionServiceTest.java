package com.closedquestionstest;

import static org.assertj.core.api.Assertions.assertThat;

import com.closedquestionstest.api.dto.QuestionOptionRequest;
import com.closedquestionstest.api.dto.QuestionUpsertRequest;
import com.closedquestionstest.domain.QuestionEntity;
import com.closedquestionstest.domain.TestEntity;
import com.closedquestionstest.repository.QuestionRepository;
import com.closedquestionstest.repository.TestRepository;
import com.closedquestionstest.service.QuestionService;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.mock.web.MockMultipartFile;

@SpringBootTest
class QuestionServiceTest {
  @TempDir
  static Path tempDir;

  @Autowired
  private QuestionService questionService;

  @Autowired
  private TestRepository testRepository;

  @Autowired
  private QuestionRepository questionRepository;

  @DynamicPropertySource
  static void properties(DynamicPropertyRegistry registry) {
    registry.add("app.storage.imageDir", () -> tempDir.toString());
  }

  @Test
  void createsAndListsQuestions() {
    TestEntity test = new TestEntity();
    test.setName("Test");
    test.setPassCode("passx");
    test.setEmail("mail@mail.pl");
    test = testRepository.save(test);

    QuestionUpsertRequest request = new QuestionUpsertRequest();
    request.setText("Question?");
    request.setCorrectCount(1);
    QuestionOptionRequest option = new QuestionOptionRequest();
    option.setText("Answer");
    option.setCorrect(true);
    request.setOptions(List.of(option));

    QuestionEntity created = questionService.createQuestion(test.getId(), request, null);
    assertThat(created.getId()).isNotNull();

    assertThat(questionService.listQuestions(test.getId())).hasSize(1);
  }

  @Test
  void updatesQuestionAndImage() {
    TestEntity test = new TestEntity();
    test.setName("Test");
    test.setPassCode("passy");
    test.setEmail("mail@mail.pl");
    test = testRepository.save(test);

    QuestionUpsertRequest request = new QuestionUpsertRequest();
    request.setText("Question?");
    request.setCorrectCount(1);
    QuestionOptionRequest option = new QuestionOptionRequest();
    option.setText("Answer");
    option.setCorrect(true);
    request.setOptions(List.of(option));

    QuestionEntity created = questionService.createQuestion(test.getId(), request, null);
    request.setText("Updated?");

    MockMultipartFile image = new MockMultipartFile("image", "photo.jpg", "image/jpeg", "data".getBytes());
    QuestionEntity updated = questionService.updateQuestion(created.getId(), request, image);
    assertThat(updated.getText()).isEqualTo("Updated?");
    assertThat(updated.getImage()).isNotNull();
    assertThat(questionService.findImage(updated.getId()).getFileName()).isNotBlank();
  }

  @Test
  void deletesQuestion() {
    TestEntity test = new TestEntity();
    test.setName("Test");
    test.setPassCode("passz");
    test.setEmail("mail@mail.pl");
    test = testRepository.save(test);

    QuestionUpsertRequest request = new QuestionUpsertRequest();
    request.setText("Question?");
    request.setCorrectCount(1);
    QuestionOptionRequest option = new QuestionOptionRequest();
    option.setText("Answer");
    option.setCorrect(true);
    request.setOptions(List.of(option));

    QuestionEntity created = questionService.createQuestion(test.getId(), request, null);
    questionService.deleteQuestion(created.getId());
    assertThat(questionRepository.findById(created.getId())).isEmpty();
  }

  @Test
  void returnsStudentQuestions() {
    TestEntity test = new TestEntity();
    test.setName("Test");
    test.setPassCode("passs");
    test.setEmail("mail@mail.pl");
    test = testRepository.save(test);

    QuestionUpsertRequest request = new QuestionUpsertRequest();
    request.setText("Question?");
    request.setCorrectCount(1);
    QuestionOptionRequest option = new QuestionOptionRequest();
    option.setText("Answer");
    option.setCorrect(true);
    request.setOptions(List.of(option));

    questionService.createQuestion(test.getId(), request, null);
    assertThat(questionService.getQuestionsForStudent(test.getId())).hasSize(1);
  }
}
