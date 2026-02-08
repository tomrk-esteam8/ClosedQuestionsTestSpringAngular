package com.closedquestionstest.api.dto;

import java.util.ArrayList;
import java.util.List;

public class AdminQuestionSummary {
  private Long id;
  private String text;
  private int correctCount;
  private String imageUrl;
  private List<AdminQuestionOptionView> options = new ArrayList<>();

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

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

  public String getImageUrl() {
    return imageUrl;
  }

  public void setImageUrl(String imageUrl) {
    this.imageUrl = imageUrl;
  }

  public List<AdminQuestionOptionView> getOptions() {
    return options;
  }

  public void setOptions(List<AdminQuestionOptionView> options) {
    this.options = options;
  }
}
