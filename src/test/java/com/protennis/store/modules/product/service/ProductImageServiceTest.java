package com.protennis.store.modules.product.service;

import com.protennis.store.modules.product.model.Product;
import com.protennis.store.modules.product.model.ProductImage;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ProductImageServiceTest {

    private final ProductImageService service = new ProductImageService();

    @Test
    void attachImages_shouldAddImagesWithCorrectOrderAndLink() {
        Product product = Product.builder().build();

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
        Product product = Product.builder().build();

        service.attachImages(product, null);

        assertTrue(product.getImages().isEmpty());
    }

    @Test
    void attachImages_emptyList_shouldDoNothing() {
        Product product = Product.builder().build();

        service.attachImages(product, List.of());

        assertTrue(product.getImages().isEmpty());
    }
}