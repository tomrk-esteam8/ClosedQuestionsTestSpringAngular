package com.closedquestionstest.repository;

import com.closedquestionstest.domain.TestEntity;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TestRepository extends JpaRepository<TestEntity, Long> {
  Optional<TestEntity> findByPassCode(String passCode);
  boolean existsByPassCode(String passCode);
}
