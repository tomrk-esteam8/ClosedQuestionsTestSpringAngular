package com.closedquestionstest.service;

import java.time.Instant;

public class StudentSession {
  private final String token;
  private final Long testId;
  private final String testName;
  private final String firstName;
  private final String lastName;
  private final String className;
  private final String email;
  private final Instant startedAt;
  private final String externalIp;
  private final String internalIp;

  public StudentSession(
      String token,
      Long testId,
      String testName,
      String firstName,
      String lastName,
      String className,
      String email,
      Instant startedAt,
      String externalIp,
      String internalIp) {
    this.token = token;
    this.testId = testId;
    this.testName = testName;
    this.firstName = firstName;
    this.lastName = lastName;
    this.className = className;
    this.email = email;
    this.startedAt = startedAt;
    this.externalIp = externalIp;
    this.internalIp = internalIp;
  }

  public String getToken() {
    return token;
  }

  public Long getTestId() {
    return testId;
  }

  public String getTestName() {
    return testName;
  }

  public String getFirstName() {
    return firstName;
  }

  public String getLastName() {
    return lastName;
  }

  public String getClassName() {
    return className;
  }

  public String getEmail() {
    return email;
  }

  public Instant getStartedAt() {
    return startedAt;
  }

  public String getExternalIp() {
    return externalIp;
  }

  public String getInternalIp() {
    return internalIp;
  }
}
