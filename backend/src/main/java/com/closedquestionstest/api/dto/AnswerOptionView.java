package com.closedquestionstest.api.dto;

public class AnswerOptionView {
  private int optionNumber;
  private String text;

  public AnswerOptionView() {}

  public AnswerOptionView(int optionNumber, String text) {
    this.optionNumber = optionNumber;
    this.text = text;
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
}
