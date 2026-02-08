package com.closedquestionstest.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "result_items")
public class ResultItemEntity {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "result_id", nullable = false)
  private ResultEntity result;

  @Column(name = "question_id", nullable = false)
  private Long questionId;

  @Column(nullable = false)
  private int scored;

  @Column(name = "max_score", nullable = false)
  private int maxScore;

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public ResultEntity getResult() {
    return result;
  }

  public void setResult(ResultEntity result) {
    this.result = result;
  }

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
}
