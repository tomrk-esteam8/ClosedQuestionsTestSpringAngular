package com.closedquestionstest.api.dto;

public class AdminQuestionOptionView {
  private int optionNumber;
  private String text;
  private boolean correct;

  public AdminQuestionOptionView() {}

  public AdminQuestionOptionView(int optionNumber, String text, boolean correct) {
    this.optionNumber = optionNumber;
    this.text = text;
    this.correct = correct;
  }

  public int getOptionNumber() {
    return optionNumber;
  }

  public void setOptionNumber(int optionNumber) {
    this.optionNumber = optionNumber;
  }

  public String getText() {
    return text;
  }

  public void setText(String text) {
    this.text = text;
  }

  public boolean isCorrect() {
    return correct;
  }

  public void setCorrect(boolean correct) {
    this.correct = correct;
  }
}
