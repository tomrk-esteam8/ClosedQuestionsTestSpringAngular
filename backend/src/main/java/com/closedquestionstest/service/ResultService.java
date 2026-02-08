package com.closedquestionstest.service;

import com.closedquestionstest.api.dto.PerQuestionResult;
import com.closedquestionstest.api.dto.ResultDetails;
import com.closedquestionstest.api.dto.ResultSummary;
import com.closedquestionstest.api.dto.SubmitAnswer;
import com.closedquestionstest.api.dto.SubmitTestRequest;
import com.closedquestionstest.api.dto.SubmitTestResponse;
import com.closedquestionstest.domain.AnswerOptionEntity;
import com.closedquestionstest.domain.QuestionEntity;
import com.closedquestionstest.domain.ResultEntity;
import com.closedquestionstest.domain.ResultItemEntity;
import com.closedquestionstest.repository.QuestionRepository;
import com.closedquestionstest.repository.ResultItemRepository;
import com.closedquestionstest.repository.ResultRepository;
import com.closedquestionstest.repository.TestRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ResultService {
  private final QuestionRepository questionRepository;
  private final ResultRepository resultRepository;
  private final ResultItemRepository resultItemRepository;
  private final StudentSessionService sessionService;
  private final TestRepository testRepository;
  private final EmailService emailService;

  public ResultService(
      QuestionRepository questionRepository,
      ResultRepository resultRepository,
      ResultItemRepository resultItemRepository,
      StudentSessionService sessionService,
      TestRepository testRepository,
      EmailService emailService) {
    this.questionRepository = questionRepository;
    this.resultRepository = resultRepository;
    this.resultItemRepository = resultItemRepository;
    this.sessionService = sessionService;
    this.testRepository = testRepository;
    this.emailService = emailService;
  }

  public SubmitTestResponse submitAnswers(SubmitTestRequest request) {
    StudentSession session = sessionService.requireSession(request.getToken());
    List<QuestionEntity> questions = questionRepository.findByTestIdOrderByIdAsc(session.getTestId());
    if (questions.isEmpty()) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No questions for test.");
    }

    Map<Long, SubmitAnswer> answerMap = new HashMap<>();
    for (SubmitAnswer answer : request.getAnswers()) {
      answerMap.put(answer.getQuestionId(), answer);
    }

    int totalScore = 0;
    int totalMax = 0;
    SubmitTestResponse response = new SubmitTestResponse();

    ResultEntity result = new ResultEntity();
    result.setTestId(session.getTestId());
    result.setTestName(session.getTestName());
    result.setStudentFirstName(session.getFirstName());
    result.setStudentLastName(session.getLastName());
    result.setClassName(session.getClassName());
    result.setEmail(session.getEmail() == null || session.getEmail().isBlank() ? "brak" : session.getEmail());
    result.setStartedAt(session.getStartedAt());
    result.setFinishedAt(Instant.now());
    result.setExternalIp(session.getExternalIp());
    result.setInternalIp(session.getInternalIp());

    for (QuestionEntity question : questions) {
      int max = question.getCorrectCount();
      totalMax += max;
      SubmitAnswer answer = answerMap.get(question.getId());
      PerQuestionResult perQuestion = new PerQuestionResult();
      perQuestion.setQuestionId(question.getId());
      perQuestion.setMaxScore(max);

      int scored = 0;
      if (answer == null || answer.getSelectedOptions().isEmpty()) {
        perQuestion.setWarning("No options selected.");
      } else if (answer.getSelectedOptions().size() > max) {
        perQuestion.setWarning("Too many options selected.");
      } else {
        Map<Integer, Boolean> correctMap = question.getOptions().stream()
            .collect(Collectors.toMap(AnswerOptionEntity::getOptionNumber, AnswerOptionEntity::isCorrect));
        for (Integer selected : answer.getSelectedOptions()) {
          if (Boolean.TRUE.equals(correctMap.get(selected))) {
            scored += 1;
          }
        }
      }

      perQuestion.setScored(scored);
      totalScore += scored;
      response.getPerQuestion().add(perQuestion);
    }

    double percent = totalMax == 0 ? 0 : Math.round((totalScore * 10000.0) / totalMax) / 100.0;
    result.setScore(totalScore);
    result.setMaxScore(totalMax);
    result.setPercent(BigDecimal.valueOf(percent));

    ResultEntity saved = resultRepository.save(result);
    for (PerQuestionResult per : response.getPerQuestion()) {
      ResultItemEntity item = new ResultItemEntity();
      item.setResult(saved);
      item.setQuestionId(per.getQuestionId());
      item.setScored(per.getScored());
      item.setMaxScore(per.getMaxScore());
      resultItemRepository.save(item);
    }

    sessionService.removeSession(request.getToken());
    sendResultEmail(saved, response, session);
    response.setScore(totalScore);
    response.setMaxScore(totalMax);
    response.setPercent(percent);
    return response;
  }

  private void sendResultEmail(ResultEntity result, SubmitTestResponse response, StudentSession session) {
    String recipient = testRepository.findById(session.getTestId())
        .map(test -> test.getEmail())
        .orElse("");
    if (recipient == null || recipient.isBlank()) {
      return;
    }
    String subject = "Results " + session.getFirstName() + " " + session.getLastName()
        + " " + session.getClassName() + ", Pkt: " + response.getScore() + "/" + response.getMaxScore();
    StringBuilder body = new StringBuilder();
    body.append("Test: ").append(result.getTestName()).append("\n");
    body.append("Student: ").append(session.getFirstName()).append(" ").append(session.getLastName()).append("\n");
    body.append("Class: ").append(session.getClassName()).append("\n");
    body.append("Email: ").append(result.getEmail()).append("\n");
    body.append("Started: ").append(result.getStartedAt()).append("\n");
    body.append("Finished: ").append(result.getFinishedAt()).append("\n");
    body.append("External IP: ").append(result.getExternalIp()).append("\n");
    body.append("Internal IP: ").append(result.getInternalIp()).append("\n\n");
    body.append("Score: ").append(result.getScore()).append("/").append(result.getMaxScore())
        .append(" (" + result.getPercent() + "%)\n");
    int index = 1;
    for (PerQuestionResult per : response.getPerQuestion()) {
      body.append("Question ").append(index++).append(": ")
          .append(per.getScored()).append("/").append(per.getMaxScore()).append("\n");
      if (per.getWarning() != null) {
        body.append("  Warning: ").append(per.getWarning()).append("\n");
      }
    }
    emailService.sendResultEmail(recipient, subject, body.toString());
  }

  public List<ResultSummary> listResults(Long testId) {
    List<ResultEntity> results = testId == null
        ? resultRepository.findAll()
        : resultRepository.findByTestIdOrderByIdDesc(testId);
    return results.stream()
        .map(result -> new ResultSummary(
            result.getId(),
            result.getStudentFirstName() + " " + result.getStudentLastName(),
            result.getClassName(),
            result.getScore(),
            result.getMaxScore(),
            result.getPercent().doubleValue(),
            result.getFinishedAt()))
        .collect(Collectors.toList());
  }

  public ResultDetails getResult(long id) {
    ResultEntity result = resultRepository.findById(id)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Result not found."));
    ResultDetails details = new ResultDetails();
    details.setId(result.getId());
    details.setTestName(result.getTestName());
    details.setStudentName(result.getStudentFirstName() + " " + result.getStudentLastName());
    details.setClassName(result.getClassName());
    details.setEmail(result.getEmail());
    details.setExternalIp(result.getExternalIp());
    details.setInternalIp(result.getInternalIp());
    details.setStartedAt(result.getStartedAt());
    details.setFinishedAt(result.getFinishedAt());
    details.setScore(result.getScore());
    details.setMaxScore(result.getMaxScore());
    details.setPercent(result.getPercent().doubleValue());
    List<ResultItemEntity> items = resultItemRepository.findByResultIdOrderByIdAsc(id);
    for (ResultItemEntity item : items) {
      PerQuestionResult per = new PerQuestionResult();
      per.setQuestionId(item.getQuestionId());
      per.setScored(item.getScored());
      per.setMaxScore(item.getMaxScore());
      details.getPerQuestion().add(per);
    }
    return details;
  }

  public void deleteResult(long id) {
    if (!resultRepository.existsById(id)) {
      throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Result not found.");
    }
    resultRepository.deleteById(id);
  }
}
