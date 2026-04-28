package com.protennis.store.modules.product.service;

import com.protennis.store.common.config.StorageProperties;
import com.protennis.store.modules.product.exception.ImageStorageException;
import com.protennis.store.modules.product.exception.InvalidImageFileException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Comparator;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ImageStorageServiceTest {

    private ImageStorageService service;
    private String uploadDir;

    @BeforeEach
    void setUp() {
        uploadDir = "test-uploads";

        StorageProperties props = new StorageProperties();
        props.setUploadDir(uploadDir);
        props.setBaseUrl("/uploads");
        props.setMaxSize(5 * 1024 * 1024);

        service = new ImageStorageService(props);
    }

    @AfterEach
    void tearDown() throws IOException {
        Path testDir = Paths.get(uploadDir);
        if (Files.exists(testDir)) {
            Files.walk(testDir)
                    .sorted(Comparator.reverseOrder())
                    .forEach(path -> {
                        try {
                            Files.deleteIfExists(path);
                        } catch (IOException ignored) {
                        }
                    });
        }
    }

    // ========== УСПЕШНАЯ ЗАГРУЗКА ==========

    @Test
    void shouldUploadValidImage() {
        MockMultipartFile file = new MockMultipartFile(
                "file", "test.jpg", "image/jpeg", "test-data".getBytes()
        );

        String url = service.upload(file);

        assertNotNull(url);
        assertTrue(url.startsWith("/uploads/"));
        assertTrue(url.endsWith(".jpg"));
    }

    @Test
    void shouldGenerateUniqueFileNames() {
        MockMultipartFile file1 = new MockMultipartFile(
                "file", "test.jpg", "image/jpeg", "data1".getBytes()
        );
        MockMultipartFile file2 = new MockMultipartFile(
                "file", "test.jpg", "image/jpeg", "data2".getBytes()
        );

        String url1 = service.upload(file1);
        String url2 = service.upload(file2);

        assertNotEquals(url1, url2);
    }

    @Test
    void shouldPersistFileToDisk() throws IOException {
        MockMultipartFile file = new MockMultipartFile(
                "file", "test.jpg", "image/jpeg", "test-data".getBytes()
        );

        String url = service.upload(file);
        String fileName = url.substring(url.lastIndexOf("/") + 1);
        Path filePath = Paths.get(uploadDir, fileName);

        assertTrue(Files.exists(filePath));
        assertArrayEquals("test-data".getBytes(), Files.readAllBytes(filePath));
    }

    // ========== ВАЛИДАЦИЯ ==========

    @Test
    void shouldThrowIfFileEmpty() {
        MockMultipartFile file = new MockMultipartFile(
                "file", "test.jpg", "image/jpeg", new byte[0]
        );

        assertThrows(InvalidImageFileException.class, () -> service.upload(file));
    }

    @Test
    void shouldThrowIfFileNull() {
        InvalidImageFileException exception = assertThrows(
                InvalidImageFileException.class, () -> service.upload(null)
        );

        assertEquals("Файл пустой", exception.getMessage());
    }

    @Test
    void shouldThrowIfFileTooLarge() {
        byte[] big = new byte[6 * 1024 * 1024];
        MockMultipartFile file = new MockMultipartFile(
                "file", "test.jpg", "image/jpeg", big
        );

        assertThrows(InvalidImageFileException.class, () -> service.upload(file));
    }

    @Test
    void shouldThrowIfNotImage() {
        MockMultipartFile file = new MockMultipartFile(
                "file", "test.txt", "text/plain", "data".getBytes()
        );

        assertThrows(InvalidImageFileException.class, () -> service.upload(file));
    }

    @Test
    void shouldThrowIfNullContentType() {
        MockMultipartFile file = new MockMultipartFile(
                "file", "test.jpg", null, "data".getBytes()
        );

        assertThrows(InvalidImageFileException.class, () -> service.upload(file));
    }

    @Test
    void shouldThrowIfNullFileName() {
        MockMultipartFile file = new MockMultipartFile(
                "file", null, "image/jpeg", "data".getBytes()
        );

        assertThrows(InvalidImageFileException.class, () -> service.upload(file));
    }

    @Test
    void shouldThrowIfNoExtension() {
        MockMultipartFile file = new MockMultipartFile(
                "file", "testfile", "image/jpeg", "data".getBytes()
        );

        assertThrows(InvalidImageFileException.class, () -> service.upload(file));
    }

    // ========== IO EXCEPTION ==========

    @Test
    void shouldThrowImageStorageExceptionOnUploadIoError() throws IOException {
        MultipartFile file = mock(MultipartFile.class);
        when(file.isEmpty()).thenReturn(false);
        when(file.getSize()).thenReturn(1024L);
        when(file.getContentType()).thenReturn("image/jpeg");
        when(file.getOriginalFilename()).thenReturn("test.jpg");
        when(file.getInputStream()).thenThrow(new IOException("Disk full"));

        assertThrows(ImageStorageException.class, () -> service.upload(file));
    }

    @Test
    void shouldThrowImageStorageExceptionOnDeleteIoError() {
        try (var mockedFiles = mockStatic(Files.class)) {
            mockedFiles.when(() -> Files.deleteIfExists(any(Path.class)))
                    .thenThrow(new IOException("Permission denied"));

            assertThrows(ImageStorageException.class,
                    () -> service.delete("/uploads/test.jpg"));
        }
    }

    // ========== УДАЛЕНИЕ ==========

    @Test
    void shouldDeleteExistingFile() {
        MockMultipartFile file = new MockMultipartFile(
                "file", "test.jpg", "image/jpeg", "test-data".getBytes()
        );

        String url = service.upload(file);
        Path filePath = Paths.get(uploadDir, url.substring(url.lastIndexOf("/") + 1));

        assertTrue(Files.exists(filePath));

        service.delete(url);

        assertFalse(Files.exists(filePath));
    }

    @Test
    void shouldNotThrowWhenDeletingNonExistentFile() {
        assertDoesNotThrow(() -> service.delete("/uploads/non-existent.jpg"));
    }

    // ========== ГРАНИЧНЫЕ СЛУЧАИ ==========

    @Test
    void shouldAcceptMaxSizeFile() {
        byte[] exactSize = new byte[5 * 1024 * 1024];
        MockMultipartFile file = new MockMultipartFile(
                "file", "test.jpg", "image/jpeg", exactSize
        );

        assertDoesNotThrow(() -> service.upload(file));
    }

    @Test
    void shouldHandleFileWithMultipleDots() {
        MockMultipartFile file = new MockMultipartFile(
                "file", "test.file.name.jpg", "image/jpeg", "test-data".getBytes()
        );

        String url = service.upload(file);

        assertNotNull(url);
        assertTrue(url.endsWith(".jpg"));
    }
}