package com.closedquestionstest.repository;

import com.closedquestionstest.domain.QuestionImageEntity;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface QuestionImageRepository extends JpaRepository<QuestionImageEntity, Long> {
  Optional<QuestionImageEntity> findByQuestionId(Long questionId);
}
