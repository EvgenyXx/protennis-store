package com.protennis.store.modules.product.service;

import com.protennis.store.common.config.StorageProperties;
import com.protennis.store.modules.product.exception.ImageStorageException;
import com.protennis.store.modules.product.exception.InvalidImageFileException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.UUID;

/**
 * Сервис загрузки изображений:
 * валидирует файл, сохраняет на диск и возвращает URL.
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
            log.error("Ошибка загрузки файла: {}", file.getOriginalFilename(), e);
            throw new ImageStorageException(file.getOriginalFilename());
        }
    }

    private String generateFileName(String originalName) {
        return UUID.randomUUID() + "." + getExtension(originalName);
    }

    private String getExtension(String name) {
        if (name == null || !name.contains(".")) {
            throw new InvalidImageFileException("Некорректное имя файла");
        }
        return name.substring(name.lastIndexOf('.') + 1);
    }

    private void validate(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new InvalidImageFileException("Файл пустой");
        }

        if (file.getSize() > properties.getMaxSize()) {
            throw new InvalidImageFileException("Файл слишком большой");
        }

        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new InvalidImageFileException("Разрешены только изображения");
        }
    }

    public void delete(String fileUrl) {
        try {
            String fileName = fileUrl.substring(fileUrl.lastIndexOf("/") + 1);
            Path path = Paths.get(properties.getUploadDir()).resolve(fileName);
            Files.deleteIfExists(path);
        } catch (IOException e) {
            log.error("Ошибка удаления файла: {}", fileUrl, e);
            throw new ImageStorageException(fileUrl);
        }
    }

    // TODO: unit + integration тесты
}