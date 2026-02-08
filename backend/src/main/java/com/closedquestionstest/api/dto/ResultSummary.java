package com.closedquestionstest.api.dto;

import java.time.Instant;

public class ResultSummary {
  private Long id;
  private String studentName;
  private String className;
  private int score;
  private int maxScore;
  private double percent;
  private Instant finishedAt;

  public ResultSummary() {}

  public ResultSummary(Long id, String studentName, String className, int score, int maxScore, double percent, Instant finishedAt) {
    this.id = id;
    this.studentName = studentName;
    this.className = className;
    this.score = score;
    this.maxScore = maxScore;
    this.percent = percent;
    this.finishedAt = finishedAt;
  }

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public String getStudentName() {
    return studentName;
  }

  public void setStudentName(String studentName) {
    this.studentName = studentName;
  }

  public String getClassName() {
    return className;
  }

  public void setClassName(String className) {
    this.className = className;
  }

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

  public Instant getFinishedAt() {
    return finishedAt;
  }

  public void setFinishedAt(Instant finishedAt) {
    this.finishedAt = finishedAt;
  }
}
