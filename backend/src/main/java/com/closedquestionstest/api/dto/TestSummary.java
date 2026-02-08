package com.closedquestionstest.api.dto;

public class TestSummary {
  private Long id;
  private String name;
  private String passCode;
  private String email;

  public TestSummary() {}

  public TestSummary(Long id, String name, String passCode, String email) {
    this.id = id;
    this.name = name;
    this.passCode = passCode;
    this.email = email;
  }

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public String getPassCode() {
    return passCode;
  }

  public void setPassCode(String passCode) {
    this.passCode = passCode;
  }

  public String getEmail() {
    return email;
  }

  public void setEmail(String email) {
    this.email = email;
  }
}
