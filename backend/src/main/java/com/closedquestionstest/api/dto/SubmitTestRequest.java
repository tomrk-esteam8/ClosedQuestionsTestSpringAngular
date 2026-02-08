package com.closedquestionstest.api.dto;

import java.util.ArrayList;
import java.util.List;

public class SubmitTestRequest {
  private String token;
  private List<SubmitAnswer> answers = new ArrayList<>();

  public String getToken() {
    return token;
  }

  public void setToken(String token) {
    this.token = token;
  }

  public List<SubmitAnswer> getAnswers() {
    return answers;
  }

  public void setAnswers(List<SubmitAnswer> answers) {
    this.answers = answers;
  }
}
