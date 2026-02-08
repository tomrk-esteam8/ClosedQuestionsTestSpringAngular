package com.closedquestionstest.api;

import com.closedquestionstest.api.dto.StudentLoginRequest;
import com.closedquestionstest.api.dto.StudentLoginResponse;
import com.closedquestionstest.api.dto.SubmitTestRequest;
import com.closedquestionstest.api.dto.SubmitTestResponse;
import com.closedquestionstest.domain.QuestionImageEntity;
import com.closedquestionstest.domain.TestEntity;
import com.closedquestionstest.service.ImageStorageService;
import com.closedquestionstest.service.QuestionService;
import com.closedquestionstest.service.StudentSession;
import com.closedquestionstest.service.StudentSessionService;
import com.closedquestionstest.service.TestService;
import com.closedquestionstest.service.ValidationService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/public")
public class PublicController {
  private final TestService testService;
  private final QuestionService questionService;
  private final StudentSessionService sessionService;
  private final ValidationService validationService;
  private final ImageStorageService imageStorageService;
  private final com.closedquestionstest.service.ResultService resultService;

  public PublicController(
      TestService testService,
      QuestionService questionService,
      StudentSessionService sessionService,
      ValidationService validationService,
      ImageStorageService imageStorageService,
      com.closedquestionstest.service.ResultService resultService) {
    this.testService = testService;
    this.questionService = questionService;
    this.sessionService = sessionService;
    this.validationService = validationService;
    this.imageStorageService = imageStorageService;
    this.resultService = resultService;
  }

  @PostMapping("/login")
  public StudentLoginResponse login(@RequestBody StudentLoginRequest request, HttpServletRequest httpRequest) {
    validationService.requireValidStudentLogin(request);
    TestEntity test = testService.findByPassCode(request.getTestPassword().trim());
    String externalIp = httpRequest.getRemoteAddr();
    String internalIp = httpRequest.getHeader("X-Forwarded-For");
    if (internalIp == null || internalIp.isBlank()) {
      internalIp = "127.0.0.1";
    }
    StudentSession session = sessionService.createSession(test, request, externalIp, internalIp);
    var questions = questionService.getQuestionsForStudent(test.getId());
    if (questions.isEmpty()) {
      throw new org.springframework.web.server.ResponseStatusException(
          org.springframework.http.HttpStatus.BAD_REQUEST, "No questions available for this test.");
    }
    StudentLoginResponse response = new StudentLoginResponse();
    response.setToken(session.getToken());
    response.setTestName(test.getName());
    response.setQuestions(questions);
    return response;
  }

  @PostMapping("/submit")
  public SubmitTestResponse submit(@RequestBody SubmitTestRequest request) {
    return resultService.submitAnswers(request);
  }

  @GetMapping(value = "/questions/{questionId}/image", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
  public ResponseEntity<byte[]> getImage(@PathVariable long questionId) {
    QuestionImageEntity image = questionService.findImage(questionId);
    byte[] data = imageStorageService.load(image.getFileName());
    return ResponseEntity.ok()
        .contentType(MediaType.parseMediaType(image.getContentType()))
        .body(data);
  }
}
