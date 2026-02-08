package com.closedquestionstest.api;

import static org.assertj.core.api.Assertions.assertThat;

import com.closedquestionstest.api.dto.AdminLoginRequest;
import com.closedquestionstest.api.dto.AdminLoginResponse;
import com.closedquestionstest.api.dto.ResultDetails;
import com.closedquestionstest.api.dto.ResultSummary;
import com.closedquestionstest.domain.ResultEntity;
import com.closedquestionstest.domain.ResultItemEntity;
import com.closedquestionstest.repository.ResultItemRepository;
import com.closedquestionstest.repository.ResultRepository;
import java.math.BigDecimal;
import java.time.Instant;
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
class AdminResultsControllerIT {
  private final RestTemplate restTemplate = new RestTemplate();

  @Value("${local.server.port}")
  private int port;

  private String baseUrl;

  @Autowired
  private ResultRepository resultRepository;

  @Autowired
  private ResultItemRepository resultItemRepository;

  @BeforeEach
  void cleanup() {
    resultItemRepository.deleteAll();
    resultRepository.deleteAll();
    baseUrl = "http://localhost:" + port;
  }

  @Test
  void canListGetAndDeleteResults() throws Exception {
    String token = loginAdmin();

    ResultEntity result = new ResultEntity();
    result.setTestId(1L);
    result.setTestName("Physics");
    result.setStudentFirstName("Jan");
    result.setStudentLastName("Kowalski");
    result.setClassName("4A");
    result.setEmail("jan@example.com");
    result.setStartedAt(Instant.now().minusSeconds(120));
    result.setFinishedAt(Instant.now());
    result.setExternalIp("127.0.0.1");
    result.setInternalIp("127.0.0.1");
    result.setScore(2);
    result.setMaxScore(3);
    result.setPercent(BigDecimal.valueOf(66.67));
    ResultEntity saved = resultRepository.save(result);

    ResultItemEntity item = new ResultItemEntity();
    item.setResult(saved);
    item.setQuestionId(10L);
    item.setScored(1);
    item.setMaxScore(2);
    resultItemRepository.save(item);

    HttpHeaders headers = jsonHeaders(token);

    ResponseEntity<java.util.List<ResultSummary>> listResponse = restTemplate.exchange(
      url("/api/admin/results"),
      HttpMethod.GET,
      new HttpEntity<>(headers),
      new ParameterizedTypeReference<java.util.List<ResultSummary>>() {});

    assertThat(listResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
    assertThat(listResponse.getBody()).isNotEmpty();
    assertThat(listResponse.getBody().get(0).getId()).isEqualTo(saved.getId());

    ResponseEntity<ResultDetails> detailsResponse = restTemplate.exchange(
      url("/api/admin/results/{id}"),
      HttpMethod.GET,
      new HttpEntity<>(headers),
      ResultDetails.class,
      saved.getId());

    assertThat(detailsResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
    assertThat(detailsResponse.getBody()).isNotNull();
    assertThat(detailsResponse.getBody().getId()).isEqualTo(saved.getId());
    assertThat(detailsResponse.getBody().getPerQuestion()).isNotEmpty();

    ResponseEntity<Void> deleted = restTemplate.exchange(
      url("/api/admin/results/{id}"),
      HttpMethod.DELETE,
      new HttpEntity<>(headers),
      Void.class,
      saved.getId());

    assertThat(deleted.getStatusCode()).isEqualTo(HttpStatus.OK);

    assertThat(resultRepository.findById(saved.getId())).isEmpty();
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
