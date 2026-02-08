package com.closedquestionstest;

import static org.assertj.core.api.Assertions.assertThat;

import com.closedquestionstest.api.dto.SubmitAnswer;
import com.closedquestionstest.api.dto.SubmitTestRequest;
import com.closedquestionstest.api.dto.SubmitTestResponse;
import com.closedquestionstest.domain.AnswerOptionEntity;
import com.closedquestionstest.domain.QuestionEntity;
import com.closedquestionstest.domain.TestEntity;
import com.closedquestionstest.repository.QuestionRepository;
import com.closedquestionstest.repository.TestRepository;
import com.closedquestionstest.service.ResultService;
import com.closedquestionstest.service.StudentSession;
import com.closedquestionstest.service.StudentSessionService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class ResultServiceTest {
  @Autowired
  private ResultService resultService;

  @Autowired
  private StudentSessionService sessionService;

  @Autowired
  private TestRepository testRepository;

  @Autowired
  private QuestionRepository questionRepository;

  @Test
  void calculatesScoreAndStoresResult() {
    TestEntity test = new TestEntity();
    test.setName("Test");
    test.setPassCode("passr");
    test.setEmail("mail@mail.pl");
    test = testRepository.save(test);

    QuestionEntity question = new QuestionEntity();
    question.setTest(test);
    question.setText("Question?");
    question.setCorrectCount(1);

    AnswerOptionEntity option1 = new AnswerOptionEntity();
    option1.setQuestion(question);
    option1.setOptionNumber(1);
    option1.setText("A");
    option1.setCorrect(true);

    AnswerOptionEntity option2 = new AnswerOptionEntity();
    option2.setQuestion(question);
    option2.setOptionNumber(2);
    option2.setText("B");
    option2.setCorrect(false);

    question.getOptions().add(option1);
    question.getOptions().add(option2);
    questionRepository.save(question);

    StudentSession session = sessionService.createSession(test, TestData.loginRequest(), "1.1.1.1", "2.2.2.2");

    SubmitAnswer answer = new SubmitAnswer();
    answer.setQuestionId(question.getId());
    answer.setSelectedOptions(List.of(1));

    SubmitTestRequest submit = new SubmitTestRequest();
    submit.setToken(session.getToken());
    submit.setAnswers(List.of(answer));

    SubmitTestResponse response = resultService.submitAnswers(submit);
    assertThat(response.getScore()).isEqualTo(1);
    assertThat(response.getMaxScore()).isEqualTo(1);
    assertThat(response.getPercent()).isEqualTo(100.0);
  }

  @Test
  void listsAndDeletesResults() {
    TestEntity test = new TestEntity();
    test.setName("Test");
    test.setPassCode("passr2");
    test.setEmail("mail@mail.pl");
    test = testRepository.save(test);

    QuestionEntity question = new QuestionEntity();
    question.setTest(test);
    question.setText("Question?");
    question.setCorrectCount(1);

    AnswerOptionEntity option1 = new AnswerOptionEntity();
    option1.setQuestion(question);
    option1.setOptionNumber(1);
    option1.setText("A");
    option1.setCorrect(true);
    question.getOptions().add(option1);
    questionRepository.save(question);

    StudentSession session = sessionService.createSession(test, TestData.loginRequest("passr2"), "1.1.1.1", "2.2.2.2");
    SubmitAnswer answer = new SubmitAnswer();
    answer.setQuestionId(question.getId());
    answer.setSelectedOptions(List.of(1));

    SubmitTestRequest submit = new SubmitTestRequest();
    submit.setToken(session.getToken());
    submit.setAnswers(List.of(answer));
    resultService.submitAnswers(submit);

    assertThat(resultService.listResults(test.getId())).isNotEmpty();
    Long resultId = resultService.listResults(test.getId()).get(0).getId();
    assertThat(resultService.getResult(resultId).getTestName()).isEqualTo("Test");

    resultService.deleteResult(resultId);
    assertThat(resultService.listResults(test.getId())).isEmpty();
  }

  private static final class TestData {
    private static com.closedquestionstest.api.dto.StudentLoginRequest loginRequest() {
      return loginRequest("passr");
    }

    private static com.closedquestionstest.api.dto.StudentLoginRequest loginRequest(String passCode) {
      com.closedquestionstest.api.dto.StudentLoginRequest request = new com.closedquestionstest.api.dto.StudentLoginRequest();
      request.setFirstName("Jan");
      request.setLastName("Kowalski");
      request.setClassName("3L");
      request.setEmail("mail@mail.pl");
      request.setTestPassword(passCode);
      return request;
    }
  }
}
