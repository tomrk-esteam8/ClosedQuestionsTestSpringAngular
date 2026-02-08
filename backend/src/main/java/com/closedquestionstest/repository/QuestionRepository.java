package com.closedquestionstest.repository;

import com.closedquestionstest.domain.QuestionEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface QuestionRepository extends JpaRepository<QuestionEntity, Long> {
  List<QuestionEntity> findByTestIdOrderByIdAsc(Long testId);
  List<QuestionEntity> findByTestIdOrderByIdDesc(Long testId);
}
