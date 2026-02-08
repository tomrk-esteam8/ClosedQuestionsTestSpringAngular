package com.closedquestionstest.api.dto;

public class StudentLoginRequest {
  private String testPassword;
  private String firstName;
  private String lastName;
  private String className;
  private String email;

  public String getTestPassword() {
    return testPassword;
  }

  public void setTestPassword(String testPassword) {
    this.testPassword = testPassword;
  }

  public String getFirstName() {
    return firstName;
  }

  public void setFirstName(String firstName) {
    this.firstName = firstName;
  }

  public String getLastName() {
    return lastName;
  }

  public void setLastName(String lastName) {
    this.lastName = lastName;
  }

  public String getClassName() {
    return className;
  }

  public void setClassName(String className) {
    this.className = className;
  }

  public String getEmail() {
    return email;
  }

  public void setEmail(String email) {
    this.email = email;
  }
}
