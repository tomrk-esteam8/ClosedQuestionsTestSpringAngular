package com.closedquestionstest.api;

import static org.assertj.core.api.Assertions.assertThat;

import com.closedquestionstest.api.dto.StudentLoginRequest;
import com.closedquestionstest.api.dto.StudentLoginResponse;
import com.closedquestionstest.api.dto.SubmitAnswer;
import com.closedquestionstest.api.dto.SubmitTestRequest;
import com.closedquestionstest.api.dto.SubmitTestResponse;
import com.closedquestionstest.domain.AnswerOptionEntity;
import com.closedquestionstest.domain.QuestionEntity;
import com.closedquestionstest.domain.TestEntity;
import com.closedquestionstest.repository.QuestionRepository;
import com.closedquestionstest.repository.TestRepository;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class PublicControllerIT {
  private final RestTemplate restTemplate = new RestTemplate();

  @Value("${local.server.port}")
  private int port;

  private String baseUrl;

  @Autowired
  private TestRepository testRepository;

  @Autowired
  private QuestionRepository questionRepository;

  @BeforeEach
  void cleanup() {
    questionRepository.deleteAll();
    testRepository.deleteAll();
    baseUrl = "http://localhost:" + port;
  }

  @Test
  void studentCanLoginAndSubmitAnswers() throws Exception {
    TestEntity test = new TestEntity();
    test.setName("Geography");
    test.setPassCode("geo-1");
    test.setEmail("geo@example.com");
    TestEntity savedTest = testRepository.save(test);

    QuestionEntity question = new QuestionEntity();
    question.setTest(savedTest);
    question.setText("Capital of France?");
    question.setCorrectCount(1);

    AnswerOptionEntity option1 = new AnswerOptionEntity();
    option1.setQuestion(question);
    option1.setOptionNumber(1);
    option1.setText("Paris");
    option1.setCorrect(true);

    AnswerOptionEntity option2 = new AnswerOptionEntity();
    option2.setQuestion(question);
    option2.setOptionNumber(2);
    option2.setText("Lyon");
    option2.setCorrect(false);

    question.getOptions().add(option1);
    question.getOptions().add(option2);
    QuestionEntity savedQuestion = questionRepository.save(question);

    StudentLoginRequest login = new StudentLoginRequest();
    login.setTestPassword("geo-1");
    login.setFirstName("Anna");
    login.setLastName("Nowak");
    login.setClassName("3B");
    login.setEmail("anna@example.com");

    ResponseEntity<StudentLoginResponse> loginResult = restTemplate.postForEntity(
      url("/api/public/login"),
      login,
      StudentLoginResponse.class);

    assertThat(loginResult.getStatusCode()).isEqualTo(HttpStatus.OK);
    assertThat(loginResult.getBody()).isNotNull();
    assertThat(loginResult.getBody().getToken()).isNotBlank();
    assertThat(loginResult.getBody().getQuestions()).isNotEmpty();

    String token = loginResult.getBody().getToken();

    SubmitAnswer answer = new SubmitAnswer();
    answer.setQuestionId(savedQuestion.getId());
    answer.setSelectedOptions(List.of(1));

    SubmitTestRequest submit = new SubmitTestRequest();
    submit.setToken(token);
    submit.setAnswers(List.of(answer));

    ResponseEntity<SubmitTestResponse> submitResult = restTemplate.postForEntity(
      url("/api/public/submit"),
      submit,
      SubmitTestResponse.class);

    assertThat(submitResult.getStatusCode()).isEqualTo(HttpStatus.OK);
    assertThat(submitResult.getBody()).isNotNull();
    assertThat(submitResult.getBody().getScore()).isEqualTo(1);
    assertThat(submitResult.getBody().getMaxScore()).isEqualTo(1);
    assertThat(submitResult.getBody().getPercent()).isEqualTo(100.0);
  }

  private String url(String path) {
    return baseUrl + path;
  }
}
