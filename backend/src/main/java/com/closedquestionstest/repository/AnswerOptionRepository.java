package com.closedquestionstest.repository;

import com.closedquestionstest.domain.AnswerOptionEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AnswerOptionRepository extends JpaRepository<AnswerOptionEntity, Long> {
  List<AnswerOptionEntity> findByQuestionIdOrderByOptionNumberAsc(Long questionId);
}
