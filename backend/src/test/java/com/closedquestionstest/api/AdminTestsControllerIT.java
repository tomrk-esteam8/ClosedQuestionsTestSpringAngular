package com.closedquestionstest.api;

import static org.assertj.core.api.Assertions.assertThat;

import com.closedquestionstest.api.dto.AdminLoginRequest;
import com.closedquestionstest.api.dto.AdminLoginResponse;
import com.closedquestionstest.api.dto.TestSummary;
import com.closedquestionstest.api.dto.TestUpsertRequest;
import com.closedquestionstest.domain.TestEntity;
import com.closedquestionstest.repository.TestRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class AdminTestsControllerIT {
  private final RestTemplate restTemplate = new RestTemplate();

  @Value("${local.server.port}")
  private int port;

  private String baseUrl;

  @Autowired
  private TestRepository testRepository;

  @BeforeEach
  void cleanup() {
    testRepository.deleteAll();
    baseUrl = "http://localhost:" + port;
  }

  @Test
  void canCreateListUpdateAndDeleteTests() throws Exception {
    String token = loginAdmin();

    TestUpsertRequest create = new TestUpsertRequest();
    create.setName("Biology");
    create.setPassCode("bio-1");
    create.setEmail("bio@example.com");

    HttpHeaders headers = jsonHeaders(token);
    ResponseEntity<TestEntity> created = restTemplate.exchange(
      url("/api/admin/tests"),
      HttpMethod.POST,
      new HttpEntity<>(create, headers),
      TestEntity.class);

    assertThat(created.getStatusCode()).isEqualTo(HttpStatus.OK);
    long id = created.getBody().getId();

    ResponseEntity<java.util.List<TestSummary>> listResponse = restTemplate.exchange(
      url("/api/admin/tests"),
      HttpMethod.GET,
      new HttpEntity<>(headers),
      new ParameterizedTypeReference<java.util.List<TestSummary>>() {});

    assertThat(listResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
    assertThat(listResponse.getBody()).isNotEmpty();
    assertThat(listResponse.getBody().get(0).getPassCode()).isEqualTo("bio-1");

    TestUpsertRequest update = new TestUpsertRequest();
    update.setName("Biology Updated");
    update.setPassCode("bio-2");
    update.setEmail("bio-updated@example.com");

    ResponseEntity<TestEntity> updated = restTemplate.exchange(
      url("/api/admin/tests/{id}"),
      HttpMethod.PUT,
      new HttpEntity<>(update, headers),
      TestEntity.class,
      id);

    assertThat(updated.getStatusCode()).isEqualTo(HttpStatus.OK);
    assertThat(updated.getBody().getPassCode()).isEqualTo("bio-2");

    ResponseEntity<Void> deleted = restTemplate.exchange(
      url("/api/admin/tests/{id}"),
      HttpMethod.DELETE,
      new HttpEntity<>(headers),
      Void.class,
      id);

    assertThat(deleted.getStatusCode()).isEqualTo(HttpStatus.OK);

    assertThat(testRepository.findById(id)).isEmpty();
  }

    private String loginAdmin() {
    AdminLoginRequest request = new AdminLoginRequest();
    request.setUsername("admin");
    request.setPassword("admin");

    ResponseEntity<AdminLoginResponse> response = restTemplate.postForEntity(
      url("/api/admin/login"),
      request,
      AdminLoginResponse.class);

    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    return response.getBody().getToken();
    }

    private HttpHeaders jsonHeaders(String token) {
    HttpHeaders headers = new HttpHeaders();
    headers.setContentType(MediaType.APPLICATION_JSON);
    headers.set("X-Admin-Token", token);
    return headers;
  }

    private String url(String path) {
      return baseUrl + path;
    }
}
