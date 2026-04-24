package com.protennis.store.modules.product.service;

import com.protennis.store.common.config.StorageProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

/**
 * Сервис для загрузки изображений на локальный диск.
 * Валидирует файл, сохраняет и возвращает URL.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class ImageStorageService {

    private final StorageProperties properties;

    public String upload(MultipartFile file) {
        validate(file);

        try {
            Path root = Paths.get(properties.getUploadDir());
            Files.createDirectories(root);

            String fileName = generateFileName(file.getOriginalFilename());
            Path destination = root.resolve(fileName);

            Files.copy(file.getInputStream(), destination, StandardCopyOption.REPLACE_EXISTING);

            return properties.getBaseUrl() + "/" + fileName;

        } catch (IOException e) {
            log.error("File upload failed: {}", file.getOriginalFilename(), e);
            throw new IllegalStateException("Failed to store file");
        }
    }

    private String generateFileName(String originalName) {
        return UUID.randomUUID() + "." + getExtension(originalName);
    }

    private String getExtension(String name) {
        if (name == null || !name.contains(".")) {
            throw new IllegalArgumentException("Invalid file name");
        }
        return name.substring(name.lastIndexOf('.') + 1);
    }

    private void validate(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File is empty");
        }
        if (file.getSize() > properties.getMaxSize()) {
            throw new IllegalArgumentException("File too large");
        }
        if (file.getContentType() == null || !file.getContentType().startsWith("image/")) {
            throw new IllegalArgumentException("Only image files allowed");
        }
    }

    // TODO: tests
}