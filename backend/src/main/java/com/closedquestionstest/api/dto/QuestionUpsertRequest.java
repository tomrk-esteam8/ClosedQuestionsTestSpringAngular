package com.closedquestionstest.api.dto;

import java.util.ArrayList;
import java.util.List;

public class QuestionUpsertRequest {
  private String text;
  private int correctCount;
  private List<QuestionOptionRequest> options = new ArrayList<>();

  public String getText() {
    return text;
  }

  public void setText(String text) {
    this.text = text;
  }

  public int getCorrectCount() {
    return correctCount;
  }

  public void setCorrectCount(int correctCount) {
    this.correctCount = correctCount;
  }

  public List<QuestionOptionRequest> getOptions() {
    return options;
  }

  public void setOptions(List<QuestionOptionRequest> options) {
    this.options = options;
  }
}
