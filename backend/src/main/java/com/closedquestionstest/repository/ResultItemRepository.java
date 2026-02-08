package com.closedquestionstest.repository;

import com.closedquestionstest.domain.ResultItemEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ResultItemRepository extends JpaRepository<ResultItemEntity, Long> {
  List<ResultItemEntity> findByResultIdOrderByIdAsc(Long resultId);
}
