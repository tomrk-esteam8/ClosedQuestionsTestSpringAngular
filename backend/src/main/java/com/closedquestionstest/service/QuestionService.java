package com.closedquestionstest.service;

import com.closedquestionstest.api.dto.AdminQuestionOptionView;
import com.closedquestionstest.api.dto.AdminQuestionSummary;
import com.closedquestionstest.api.dto.AnswerOptionView;
import com.closedquestionstest.api.dto.QuestionForStudent;
import com.closedquestionstest.api.dto.QuestionOptionRequest;
import com.closedquestionstest.api.dto.QuestionUpsertRequest;
import com.closedquestionstest.domain.AnswerOptionEntity;
import com.closedquestionstest.domain.QuestionEntity;
import com.closedquestionstest.domain.QuestionImageEntity;
import com.closedquestionstest.domain.TestEntity;
import com.closedquestionstest.repository.QuestionImageRepository;
import com.closedquestionstest.repository.QuestionRepository;
import com.closedquestionstest.repository.TestRepository;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@Service
public class QuestionService {
  private final QuestionRepository questionRepository;
  private final TestRepository testRepository;
  private final QuestionImageRepository imageRepository;
  private final ValidationService validationService;
  private final ImageStorageService imageStorageService;

  public QuestionService(
      QuestionRepository questionRepository,
      TestRepository testRepository,
      QuestionImageRepository imageRepository,
      ValidationService validationService,
      ImageStorageService imageStorageService) {
    this.questionRepository = questionRepository;
    this.testRepository = testRepository;
    this.imageRepository = imageRepository;
    this.validationService = validationService;
    this.imageStorageService = imageStorageService;
  }

  public List<AdminQuestionSummary> listQuestions(long testId) {
    return questionRepository.findByTestIdOrderByIdAsc(testId).stream()
        .map(this::toAdminSummary)
        .collect(Collectors.toList());
  }

  public QuestionEntity createQuestion(long testId, QuestionUpsertRequest request, MultipartFile image) {
    validationService.requireValidQuestionUpsert(request);
    TestEntity test = testRepository.findById(testId)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Test not found."));
    QuestionEntity entity = new QuestionEntity();
    entity.setTest(test);
    applyQuestionData(entity, request);
    QuestionEntity saved = questionRepository.save(entity);
    if (image != null && !image.isEmpty()) {
      attachImage(saved, image);
    }
    return saved;
  }

  public QuestionEntity updateQuestion(long questionId, QuestionUpsertRequest request, MultipartFile image) {
    validationService.requireValidQuestionUpsert(request);
    QuestionEntity entity = questionRepository.findById(questionId)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Question not found."));
    applyQuestionData(entity, request);
    QuestionEntity saved = questionRepository.save(entity);
    if (image != null && !image.isEmpty()) {
      replaceImage(saved, image);
    }
    return saved;
  }

  public void deleteQuestion(long questionId) {
    QuestionEntity entity = questionRepository.findById(questionId)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Question not found."));
    QuestionImageEntity image = entity.getImage();
    if (image != null) {
      imageStorageService.delete(image.getFileName());
    }
    questionRepository.delete(entity);
  }

  public List<QuestionForStudent> getQuestionsForStudent(long testId) {
    List<QuestionEntity> questions = new ArrayList<>(questionRepository.findByTestIdOrderByIdAsc(testId));
    Collections.shuffle(questions);
    return questions.stream().map(this::toStudentView).collect(Collectors.toList());
  }

  public QuestionImageEntity findImage(long questionId) {
    return imageRepository.findByQuestionId(questionId)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Image not found."));
  }

  private void applyQuestionData(QuestionEntity entity, QuestionUpsertRequest request) {
    entity.setText(request.getText().trim());
    entity.setCorrectCount(request.getCorrectCount());
    entity.getOptions().clear();
    List<QuestionOptionRequest> options = request.getOptions();
    for (int i = 0; i < options.size(); i++) {
      QuestionOptionRequest option = options.get(i);
      AnswerOptionEntity answer = new AnswerOptionEntity();
      answer.setQuestion(entity);
      answer.setOptionNumber(i + 1);
      answer.setText(option.getText().trim());
      answer.setCorrect(option.isCorrect());
      entity.getOptions().add(answer);
    }
  }

  private void attachImage(QuestionEntity question, MultipartFile image) {
    ImageStorageService.StoredImage stored = imageStorageService.store(image);
    QuestionImageEntity imageEntity = new QuestionImageEntity();
    imageEntity.setQuestion(question);
    imageEntity.setFileName(stored.fileName());
    imageEntity.setContentType(stored.contentType());
    imageEntity.setSizeBytes(stored.sizeBytes());
    question.setImage(imageEntity);
    questionRepository.save(question);
  }

  private void replaceImage(QuestionEntity question, MultipartFile image) {
    QuestionImageEntity existing = question.getImage();
    if (existing != null) {
      imageStorageService.delete(existing.getFileName());
      question.setImage(null);
    }
    attachImage(question, image);
  }

  private AdminQuestionSummary toAdminSummary(QuestionEntity entity) {
    AdminQuestionSummary summary = new AdminQuestionSummary();
    summary.setId(entity.getId());
    summary.setText(entity.getText());
    summary.setCorrectCount(entity.getCorrectCount());
    if (entity.getImage() != null) {
      summary.setImageUrl("/api/public/questions/" + entity.getId() + "/image");
    }
    summary.setOptions(entity.getOptions().stream()
        .map(option -> new AdminQuestionOptionView(option.getOptionNumber(), option.getText(), option.isCorrect()))
        .collect(Collectors.toList()));
    return summary;
  }

  private QuestionForStudent toStudentView(QuestionEntity entity) {
    QuestionForStudent question = new QuestionForStudent();
    question.setId(entity.getId());
    question.setText(entity.getText());
    question.setCorrectCount(entity.getCorrectCount());
    if (entity.getImage() != null) {
      question.setImageUrl("/api/public/questions/" + entity.getId() + "/image");
    }
    question.setOptions(entity.getOptions().stream()
        .map(option -> new AnswerOptionView(option.getOptionNumber(), option.getText()))
        .collect(Collectors.toList()));
    return question;
  }
}
