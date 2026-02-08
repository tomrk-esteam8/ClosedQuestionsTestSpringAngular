package com.closedquestionstest.api.dto;

import java.util.ArrayList;
import java.util.List;

public class SubmitAnswer {
  private Long questionId;
  private List<Integer> selectedOptions = new ArrayList<>();

  public Long getQuestionId() {
    return questionId;
  }

  public void setQuestionId(Long questionId) {
    this.questionId = questionId;
  }

  public List<Integer> getSelectedOptions() {
    return selectedOptions;
  }

  public void setSelectedOptions(List<Integer> selectedOptions) {
    this.selectedOptions = selectedOptions;
  }
}
