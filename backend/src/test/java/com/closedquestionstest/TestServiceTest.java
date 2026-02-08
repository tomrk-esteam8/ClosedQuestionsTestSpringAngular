package com.closedquestionstest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.closedquestionstest.api.dto.TestSummary;
import com.closedquestionstest.api.dto.TestUpsertRequest;
import com.closedquestionstest.domain.TestEntity;
import com.closedquestionstest.repository.TestRepository;
import com.closedquestionstest.service.TestService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.web.server.ResponseStatusException;

@SpringBootTest
class TestServiceTest {
  @Autowired
  private TestService testService;

  @Autowired
  private TestRepository testRepository;

  @Test
  void createsAndListsTests() {
    TestUpsertRequest request = new TestUpsertRequest();
    request.setName("Math");
    request.setPassCode("math1");
    request.setEmail("mail@mail.pl");
    testService.createTest(request);

    List<TestSummary> tests = testService.listTests();
    assertThat(tests).anyMatch(test -> test.getPassCode().equals("math1"));
  }

  @Test
  void updatesTest() {
    TestEntity entity = new TestEntity();
    entity.setName("A");
    entity.setPassCode("a1");
    entity.setEmail("mail@mail.pl");
    TestEntity saved = testRepository.save(entity);

    TestUpsertRequest request = new TestUpsertRequest();
    request.setName("B");
    request.setPassCode("a1");
    request.setEmail("new@mail.pl");
    TestEntity updated = testService.updateTest(saved.getId(), request);
    assertThat(updated.getName()).isEqualTo("B");
  }

  @Test
  void deletesTest() {
    TestEntity entity = new TestEntity();
    entity.setName("A");
    entity.setPassCode("a2");
    entity.setEmail("mail@mail.pl");
    TestEntity saved = testRepository.save(entity);

    testService.deleteTest(saved.getId());
    assertThat(testRepository.findById(saved.getId())).isEmpty();
  }

  @Test
  void rejectsDuplicatePassCode() {
    TestEntity entity = new TestEntity();
    entity.setName("A");
    entity.setPassCode("dup1");
    entity.setEmail("mail@mail.pl");
    testRepository.save(entity);

    TestUpsertRequest request = new TestUpsertRequest();
    request.setName("B");
    request.setPassCode("dup1");
    request.setEmail("mail@mail.pl");

    assertThatThrownBy(() -> testService.createTest(request))
        .isInstanceOf(ResponseStatusException.class);
  }

  @Test
  void findsByPassCode() {
    TestEntity entity = new TestEntity();
    entity.setName("Find");
    entity.setPassCode("find1");
    entity.setEmail("mail@mail.pl");
    testRepository.save(entity);

    TestEntity found = testService.findByPassCode("find1");
    assertThat(found.getName()).isEqualTo("Find");
  }
}
