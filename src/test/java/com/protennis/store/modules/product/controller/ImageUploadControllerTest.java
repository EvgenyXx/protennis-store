package com.protennis.store.modules.product.controller;

import com.protennis.store.modules.product.service.ImageStorageService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ImageUploadControllerTest {

    @Mock
    private ImageStorageService storageService;

    @InjectMocks
    private ImageUploadController controller;

    @Test
    void shouldUploadFilesSuccessfully() {
        MockMultipartFile file1 = new MockMultipartFile(
                "files", "img1.jpg", "image/jpeg", "test".getBytes()
        );

        MockMultipartFile file2 = new MockMultipartFile(
                "files", "img2.jpg", "image/jpeg", "test".getBytes()
        );

        when(storageService.upload(any())).thenReturn("/uploads/test.jpg");

        var response = controller.upload(List.of(file1, file2));

        assertNotNull(response);
        assertEquals(2, response.getUrls().size());
        verify(storageService, times(2)).upload(any());
    }

    @Test
    void shouldThrowExceptionWhenFilesEmpty() {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> controller.upload(List.of())
        );

        assertEquals("No files provided", ex.getMessage());
    }

    @Test
    void shouldThrowExceptionWhenFilesNull() {
        assertThrows(
                IllegalArgumentException.class,
                () -> controller.upload(null)
        );
    }
}