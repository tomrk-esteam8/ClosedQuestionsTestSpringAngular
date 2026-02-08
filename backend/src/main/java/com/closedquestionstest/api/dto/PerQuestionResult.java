package com.closedquestionstest.api.dto;

public class PerQuestionResult {
  private Long questionId;
  private int scored;
  private int maxScore;
  private String warning;

  public Long getQuestionId() {
    return questionId;
  }

  public void setQuestionId(Long questionId) {
    this.questionId = questionId;
  }

  public int getScored() {
    return scored;
  }

  public void setScored(int scored) {
    this.scored = scored;
  }

  public int getMaxScore() {
    return maxScore;
  }

  public void setMaxScore(int maxScore) {
    this.maxScore = maxScore;
  }

  public String getWarning() {
    return warning;
  }

  public void setWarning(String warning) {
    this.warning = warning;
  }
}
