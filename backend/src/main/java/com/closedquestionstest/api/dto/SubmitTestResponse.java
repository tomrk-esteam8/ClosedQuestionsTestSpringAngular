package com.closedquestionstest.api.dto;

import java.util.ArrayList;
import java.util.List;

public class SubmitTestResponse {
  private int score;
  private int maxScore;
  private double percent;
  private List<PerQuestionResult> perQuestion = new ArrayList<>();

  public int getScore() {
    return score;
  }

  public void setScore(int score) {
    this.score = score;
  }

  public int getMaxScore() {
    return maxScore;
  }

  public void setMaxScore(int maxScore) {
    this.maxScore = maxScore;
  }

  public double getPercent() {
    return percent;
  }

  public void setPercent(double percent) {
    this.percent = percent;
  }

  public List<PerQuestionResult> getPerQuestion() {
    return perQuestion;
  }

  public void setPerQuestion(List<PerQuestionResult> perQuestion) {
    this.perQuestion = perQuestion;
  }
}
