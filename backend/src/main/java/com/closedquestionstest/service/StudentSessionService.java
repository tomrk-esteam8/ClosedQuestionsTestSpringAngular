package com.closedquestionstest.service;

import com.closedquestionstest.api.dto.StudentLoginRequest;
import com.closedquestionstest.config.AppProperties;
import com.closedquestionstest.domain.TestEntity;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class StudentSessionService {
  private final AppProperties properties;
  private final Map<String, SessionEntry> sessions = new ConcurrentHashMap<>();

  public StudentSessionService(AppProperties properties) {
    this.properties = properties;
  }

  public StudentSession createSession(TestEntity test, StudentLoginRequest request, String externalIp, String internalIp) {
    String token = UUID.randomUUID().toString();
    Instant startedAt = Instant.now();
    Instant expiresAt = startedAt.plus(properties.getSession().getTtlMinutes(), ChronoUnit.MINUTES);
    StudentSession session = new StudentSession(
        token,
        test.getId(),
        test.getName(),
        request.getFirstName(),
        request.getLastName(),
        request.getClassName(),
        request.getEmail(),
        startedAt,
        externalIp,
        internalIp);
    sessions.put(token, new SessionEntry(session, expiresAt));
    return session;
  }

  public StudentSession requireSession(String token) {
    SessionEntry entry = sessions.get(token);
    if (entry == null || entry.expiresAt().isBefore(Instant.now())) {
      sessions.remove(token);
      throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Session expired.");
    }
    return entry.session();
  }

  public void removeSession(String token) {
    sessions.remove(token);
  }

  private record SessionEntry(StudentSession session, Instant expiresAt) {}
}
