package com.closedquestionstest.service;

import com.closedquestionstest.api.dto.AdminLoginRequest;
import com.closedquestionstest.api.dto.QuestionOptionRequest;
import com.closedquestionstest.api.dto.QuestionUpsertRequest;
import com.closedquestionstest.api.dto.StudentLoginRequest;
import com.closedquestionstest.api.dto.TestUpsertRequest;
import java.util.regex.Pattern;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class ValidationService {
  private static final Pattern NAME_PATTERN = Pattern.compile("^[\\p{L}]+$");
  private static final Pattern LAST_NAME_PATTERN = Pattern.compile("^[\\p{L}-]+$");
  private static final Pattern CLASS_PATTERN = Pattern.compile("^[A-Za-z0-9/]+$");

  public boolean isValidFirstName(String value) {
    return StringUtils.hasText(value) && NAME_PATTERN.matcher(value).matches();
  }

  public boolean isValidLastName(String value) {
    return StringUtils.hasText(value) && LAST_NAME_PATTERN.matcher(value).matches();
  }

  public boolean isValidClassGroup(String value) {
    return StringUtils.hasText(value) && CLASS_PATTERN.matcher(value).matches();
  }

  public boolean isValidEmail(String value) {
    if (!StringUtils.hasText(value)) {
      return true;
    }
    int at = value.indexOf('@');
    return at > 0 && at < value.length() - 1;
  }

  public void requireValidStudentLogin(StudentLoginRequest request) {
    if (!StringUtils.hasText(request.getTestPassword())) {
      throw new IllegalArgumentException("Test password is required.");
    }
    if (!isValidFirstName(request.getFirstName())) {
      throw new IllegalArgumentException("First name is invalid.");
    }
    if (!isValidLastName(request.getLastName())) {
      throw new IllegalArgumentException("Last name is invalid.");
    }
    if (!isValidClassGroup(request.getClassName())) {
      throw new IllegalArgumentException("Class name is invalid.");
    }
    if (!isValidEmail(request.getEmail())) {
      throw new IllegalArgumentException("Email is invalid.");
    }
  }

  public void requireValidTestUpsert(TestUpsertRequest request) {
    if (!StringUtils.hasText(request.getName())) {
      throw new IllegalArgumentException("Test name is required.");
    }
    if (!StringUtils.hasText(request.getPassCode())) {
      throw new IllegalArgumentException("Test pass code is required.");
    }
    if (!StringUtils.hasText(request.getEmail()) || !isValidEmail(request.getEmail())) {
      throw new IllegalArgumentException("Email is invalid.");
    }
  }

  public void requireValidQuestionUpsert(QuestionUpsertRequest request) {
    if (!StringUtils.hasText(request.getText())) {
      throw new IllegalArgumentException("Question text is required.");
    }
    if (request.getOptions().isEmpty()) {
      throw new IllegalArgumentException("At least one option is required.");
    }
    long correct = request.getOptions().stream().filter(QuestionOptionRequest::isCorrect).count();
    if (request.getCorrectCount() <= 0 || request.getCorrectCount() != correct) {
      throw new IllegalArgumentException("Correct count must match selected options.");
    }
  }

  public void requireValidAdminLogin(AdminLoginRequest request) {
    if (!StringUtils.hasText(request.getUsername()) || !StringUtils.hasText(request.getPassword())) {
      throw new IllegalArgumentException("Username and password are required.");
    }
  }
}
