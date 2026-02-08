package com.closedquestionstest.api.dto;

import java.util.ArrayList;
import java.util.List;

public class StudentLoginResponse {
  private String token;
  private String testName;
  private List<QuestionForStudent> questions = new ArrayList<>();

  public String getToken() {
    return token;
  }

  public void setToken(String token) {
    this.token = token;
  }

  public String getTestName() {
    return testName;
  }

  public void setTestName(String testName) {
    this.testName = testName;
  }

  public List<QuestionForStudent> getQuestions() {
    return questions;
  }

  public void setQuestions(List<QuestionForStudent> questions) {
    this.questions = questions;
  }
}
