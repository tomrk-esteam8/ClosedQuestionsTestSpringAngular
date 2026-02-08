package com.closedquestionstest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.closedquestionstest.api.dto.AdminLoginRequest;
import com.closedquestionstest.api.dto.QuestionOptionRequest;
import com.closedquestionstest.api.dto.QuestionUpsertRequest;
import com.closedquestionstest.api.dto.StudentLoginRequest;
import com.closedquestionstest.api.dto.TestUpsertRequest;
import com.closedquestionstest.service.ValidationService;
import java.util.List;
import org.junit.jupiter.api.Test;

class ValidationServiceTest {
  private final ValidationService validationService = new ValidationService();

  @Test
  void validatesNamesAndClass() {
    assertThat(validationService.isValidFirstName("Jan")).isTrue();
    assertThat(validationService.isValidFirstName("Jan1")).isFalse();
    assertThat(validationService.isValidLastName("Kowalski")).isTrue();
    assertThat(validationService.isValidLastName("Kowalski-Nowak")).isTrue();
    assertThat(validationService.isValidLastName("Kowalski1")).isFalse();
    assertThat(validationService.isValidClassGroup("3L/1")).isTrue();
    assertThat(validationService.isValidClassGroup("3L*1")).isFalse();
  }

  @Test
  void validatesEmail() {
    assertThat(validationService.isValidEmail("")).isTrue();
    assertThat(validationService.isValidEmail("a@b")).isTrue();
    assertThat(validationService.isValidEmail("ab")).isFalse();
  }

  @Test
  void requiresValidStudentLogin() {
    StudentLoginRequest request = new StudentLoginRequest();
    request.setTestPassword("code");
    request.setFirstName("Jan");
    request.setLastName("Kowalski");
    request.setClassName("3L");
    request.setEmail("a@b");
    validationService.requireValidStudentLogin(request);

    request.setFirstName("Jan1");
    assertThatThrownBy(() -> validationService.requireValidStudentLogin(request))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void requiresValidTestUpsert() {
    TestUpsertRequest request = new TestUpsertRequest();
    request.setName("Test");
    request.setPassCode("pass");
    request.setEmail("mail@mail.pl");
    validationService.requireValidTestUpsert(request);

    request.setEmail("bad");
    assertThatThrownBy(() -> validationService.requireValidTestUpsert(request))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void requiresValidQuestionUpsert() {
    QuestionUpsertRequest request = new QuestionUpsertRequest();
    request.setText("Q1");
    request.setCorrectCount(1);
    QuestionOptionRequest option = new QuestionOptionRequest();
    option.setText("A");
    option.setCorrect(true);
    request.setOptions(List.of(option));
    validationService.requireValidQuestionUpsert(request);

    request.setCorrectCount(2);
    assertThatThrownBy(() -> validationService.requireValidQuestionUpsert(request))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void requiresValidAdminLogin() {
    AdminLoginRequest request = new AdminLoginRequest();
    request.setUsername("admin");
    request.setPassword("admin");
    validationService.requireValidAdminLogin(request);

    request.setPassword("");
    assertThatThrownBy(() -> validationService.requireValidAdminLogin(request))
        .isInstanceOf(IllegalArgumentException.class);
  }
}
