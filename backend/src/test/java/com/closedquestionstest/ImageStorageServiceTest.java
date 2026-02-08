package com.closedquestionstest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.closedquestionstest.service.ImageStorageService;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.server.ResponseStatusException;

@SpringBootTest
class ImageStorageServiceTest {
  @TempDir
  static Path tempDir;

  @Autowired
  private ImageStorageService storageService;

  @DynamicPropertySource
  static void properties(DynamicPropertyRegistry registry) {
    registry.add("app.storage.imageDir", () -> tempDir.toString());
  }

  @BeforeEach
  void ensureDir() throws Exception {
    Files.createDirectories(tempDir);
  }

  @Test
  void storesAndLoadsImage() {
    MockMultipartFile file = new MockMultipartFile(
        "image", "photo.jpg", "image/jpeg", "data".getBytes());
    ImageStorageService.StoredImage stored = storageService.store(file);
    byte[] loaded = storageService.load(stored.fileName());
    assertThat(new String(loaded)).isEqualTo("data");
  }

  @Test
  void rejectsUnsupportedType() {
    MockMultipartFile file = new MockMultipartFile(
        "image", "photo.txt", "text/plain", "data".getBytes());
    assertThatThrownBy(() -> storageService.store(file))
        .isInstanceOf(ResponseStatusException.class);
  }

  @Test
  void deletesImage() {
    MockMultipartFile file = new MockMultipartFile(
        "image", "photo.jpg", "image/jpeg", "data".getBytes());
    ImageStorageService.StoredImage stored = storageService.store(file);
    storageService.delete(stored.fileName());
    assertThatThrownBy(() -> storageService.load(stored.fileName()))
        .isInstanceOf(ResponseStatusException.class);
  }
}
