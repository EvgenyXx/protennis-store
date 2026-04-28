package com.protennis.store.modules.product.service;

import com.protennis.store.modules.product.model.Product;
import com.protennis.store.modules.product.model.ProductImage;
import com.protennis.store.modules.product.repository.ProductImageRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductImageServiceTest {

    @Mock
    private ProductImageRepository productImageRepository;

    @Mock
    private ImageStorageService storageService;

    @InjectMocks
    private ProductImageService service;

    @Test
    void attachImages_shouldAddImagesWithCorrectOrderAndLink() {
        Product product = Product.builder()
                .images(new ArrayList<>())
                .build();

        List<String> urls = List.of("img1.jpg", "img2.jpg");

        service.attachImages(product, urls);

        assertEquals(2, product.getImages().size());

        ProductImage first = product.getImages().get(0);
        ProductImage second = product.getImages().get(1);

        assertAll(
                () -> assertEquals("img1.jpg", first.getUrl()),
                () -> assertEquals(0, first.getSortOrder()),
                () -> assertEquals(product, first.getProduct()),
                () -> assertEquals("img2.jpg", second.getUrl()),
                () -> assertEquals(1, second.getSortOrder()),
                () -> assertEquals(product, second.getProduct())
        );
    }

    @Test
    void attachImages_nullList_shouldDoNothing() {
        Product product = Product.builder()
                .images(new ArrayList<>())
                .build();

        service.attachImages(product, null);

        assertTrue(product.getImages().isEmpty());
    }

    @Test
    void attachImages_emptyList_shouldDoNothing() {
        Product product = Product.builder()
                .images(new ArrayList<>())
                .build();

        service.attachImages(product, List.of());

        assertTrue(product.getImages().isEmpty());
    }

    // 🔥 НОВОЕ — SUCCESS
    @Test
    void removeImage_success() {
        Product product = new Product();
        product.setImages(new ArrayList<>());

        ProductImage image = ProductImage.builder()
                .id(1L)
                .url("img.jpg")
                .product(product)
                .build();

        product.getImages().add(image);

        service.removeImage(product, 1L);

        assertTrue(product.getImages().isEmpty());
        verify(productImageRepository).delete(image);
        verify(storageService).delete("img.jpg");
    }

    // 🔥 НОВОЕ — NOT FOUND
    @Test
    void removeImage_notFound_shouldThrow() {
        Product product = new Product();
        product.setImages(new ArrayList<>());

        assertThrows(RuntimeException.class,
                () -> service.removeImage(product, 999L));

        verifyNoInteractions(productImageRepository, storageService);
    }
}