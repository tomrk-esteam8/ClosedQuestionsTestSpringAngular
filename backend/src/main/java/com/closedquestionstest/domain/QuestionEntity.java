package com.closedquestionstest.domain;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "questions")
public class QuestionEntity {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "test_id", nullable = false)
  private TestEntity test;

  @Column(nullable = false)
  private String text;

  @Column(name = "correct_count", nullable = false)
  private int correctCount;

  @OneToMany(mappedBy = "question", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
  private List<AnswerOptionEntity> options = new ArrayList<>();

  @OneToOne(mappedBy = "question", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
  private QuestionImageEntity image;

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public TestEntity getTest() {
    return test;
  }

  public void setTest(TestEntity test) {
    this.test = test;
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

  public List<AnswerOptionEntity> getOptions() {
    return options;
  }

  public void setOptions(List<AnswerOptionEntity> options) {
    this.options = options;
  }

  public QuestionImageEntity getImage() {
    return image;
  }

  public void setImage(QuestionImageEntity image) {
    this.image = image;
  }
}
