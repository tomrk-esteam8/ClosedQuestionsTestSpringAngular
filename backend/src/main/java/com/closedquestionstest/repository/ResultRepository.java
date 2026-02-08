package com.closedquestionstest.repository;

import com.closedquestionstest.domain.ResultEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ResultRepository extends JpaRepository<ResultEntity, Long> {
  List<ResultEntity> findByTestIdOrderByIdDesc(Long testId);
}
