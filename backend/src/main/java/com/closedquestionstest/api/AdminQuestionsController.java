package com.closedquestionstest.api;

import com.closedquestionstest.api.dto.AdminQuestionSummary;
import com.closedquestionstest.api.dto.QuestionUpsertRequest;
import com.closedquestionstest.domain.QuestionEntity;
import com.closedquestionstest.service.AdminAuthService;
import com.closedquestionstest.service.QuestionService;
import java.util.List;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/admin")
public class AdminQuestionsController {
  private final AdminAuthService authService;
  private final QuestionService questionService;

  public AdminQuestionsController(AdminAuthService authService, QuestionService questionService) {
    this.authService = authService;
    this.questionService = questionService;
  }

  @GetMapping("/tests/{testId}/questions")
  public List<AdminQuestionSummary> list(@RequestHeader("X-Admin-Token") String token, @PathVariable long testId) {
    authService.requireValidToken(token);
    return questionService.listQuestions(testId);
  }

  @PostMapping(value = "/tests/{testId}/questions", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  public QuestionEntity create(
      @RequestHeader("X-Admin-Token") String token,
      @PathVariable long testId,
      @RequestPart("payload") QuestionUpsertRequest request,
      @RequestPart(value = "image", required = false) MultipartFile image) {
    authService.requireValidToken(token);
    return questionService.createQuestion(testId, request, image);
  }

  @PutMapping(value = "/questions/{questionId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  public QuestionEntity update(
      @RequestHeader("X-Admin-Token") String token,
      @PathVariable long questionId,
      @RequestPart("payload") QuestionUpsertRequest request,
      @RequestPart(value = "image", required = false) MultipartFile image) {
    authService.requireValidToken(token);
    return questionService.updateQuestion(questionId, request, image);
  }

  @DeleteMapping("/questions/{questionId}")
  public void delete(@RequestHeader("X-Admin-Token") String token, @PathVariable long questionId) {
    authService.requireValidToken(token);
    questionService.deleteQuestion(questionId);
  }
}
