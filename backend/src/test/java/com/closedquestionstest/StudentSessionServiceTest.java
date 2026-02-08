package com.closedquestionstest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.closedquestionstest.api.dto.StudentLoginRequest;
import com.closedquestionstest.domain.TestEntity;
import com.closedquestionstest.service.StudentSession;
import com.closedquestionstest.service.StudentSessionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.web.server.ResponseStatusException;

@SpringBootTest
class StudentSessionServiceTest {
  @Autowired
  private StudentSessionService sessionService;

  @Test
  void createsAndRetrievesSession() {
    TestEntity test = new TestEntity();
    test.setId(1L);
    test.setName("Test");
    StudentLoginRequest request = new StudentLoginRequest();
    request.setFirstName("Jan");
    request.setLastName("Kowalski");
    request.setClassName("3L");
    request.setEmail("mail@mail.pl");

    StudentSession session = sessionService.createSession(test, request, "1.1.1.1", "2.2.2.2");
    StudentSession loaded = sessionService.requireSession(session.getToken());
    assertThat(loaded.getTestName()).isEqualTo("Test");
  }

  @Test
  void removesSession() {
    TestEntity test = new TestEntity();
    test.setId(1L);
    test.setName("Test");
    StudentLoginRequest request = new StudentLoginRequest();
    request.setFirstName("Jan");
    request.setLastName("Kowalski");
    request.setClassName("3L");
    request.setEmail("mail@mail.pl");

    StudentSession session = sessionService.createSession(test, request, "1.1.1.1", "2.2.2.2");
    sessionService.removeSession(session.getToken());
    assertThatThrownBy(() -> sessionService.requireSession(session.getToken()))
        .isInstanceOf(ResponseStatusException.class);
  }
}
