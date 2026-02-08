package com.closedquestionstest.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Set;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ImageStorageService {
  private static final Set<String> ALLOWED_TYPES = Set.of("image/jpeg", "image/png");
  private final Path imageDir;

  public ImageStorageService(com.closedquestionstest.config.AppProperties properties) {
    this.imageDir = Path.of(properties.getStorage().getImageDir());
  }

  public StoredImage store(MultipartFile file) {
    if (file == null || file.isEmpty()) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Image file is required.");
    }
    if (!ALLOWED_TYPES.contains(file.getContentType())) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unsupported image type.");
    }
    try {
      Files.createDirectories(imageDir);
      String extension = file.getContentType().equals("image/png") ? ".png" : ".jpg";
      String fileName = UUID.randomUUID() + extension;
      Path target = imageDir.resolve(fileName);
      Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
      return new StoredImage(fileName, file.getContentType(), file.getSize());
    } catch (IOException ex) {
      throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to store image.");
    }
  }

  public byte[] load(String fileName) {
    try {
      return Files.readAllBytes(imageDir.resolve(fileName));
    } catch (IOException ex) {
      throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Image not found.");
    }
  }

  public void delete(String fileName) {
    if (fileName == null || fileName.isBlank()) {
      return;
    }
    try {
      Files.deleteIfExists(imageDir.resolve(fileName));
    } catch (IOException ex) {
      throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to delete image.");
    }
  }

  public record StoredImage(String fileName, String contentType, long sizeBytes) {}
}
