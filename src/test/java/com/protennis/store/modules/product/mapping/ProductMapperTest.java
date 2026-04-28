package com.protennis.store.modules.product.mapping;

import com.protennis.store.modules.product.dto.request.CreateProductRequest;
import com.protennis.store.modules.product.dto.request.UpdateProductRequest;
import com.protennis.store.modules.product.dto.response.ProductCardResponse;
import com.protennis.store.modules.product.dto.response.ProductResponse;
import com.protennis.store.modules.product.model.Category;
import com.protennis.store.modules.product.model.Product;
import com.protennis.store.modules.product.model.ProductImage;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ProductMapperTest {

    private final ProductMapper mapper = Mappers.getMapper(ProductMapper.class);

    // ==================== toEntity ====================

    @Test
    void shouldMapToEntity() {
        CreateProductRequest request = CreateProductRequest.builder()
                .name("Nike")
                .description("desc")
                .price(BigDecimal.valueOf(100.0))
                .brand("Nike")
                .categoryId(1L)
                .stock(10)
                .images(List.of("url1", "url2"))
                .build();

        Product product = mapper.toEntity(request);

        assertNotNull(product);
        assertEquals("Nike", product.getName());
        assertEquals("desc", product.getDescription());
        assertEquals(BigDecimal.valueOf(100.0), product.getPrice());
        assertEquals("Nike", product.getBrand());
        assertEquals(10, product.getStock());

        // игнорируемые поля
        assertNull(product.getId());
        assertNull(product.getCreatedAt());
        assertNull(product.getUpdatedAt());
        assertNull(product.getCategory());
        assertTrue(product.getImages() == null || product.getImages().isEmpty());
    }

    @Test
    void shouldMapToEntityWithNullFields() {
        CreateProductRequest request = CreateProductRequest.builder()
                .name("Test")
                .price(BigDecimal.ONE)
                .stock(0)
                .build();

        Product product = mapper.toEntity(request);

        assertNotNull(product);
        assertNull(product.getDescription());
        assertNull(product.getBrand());
        assertNull(product.getCategory());
    }

    // ==================== toResponse ====================

    @Test
    void shouldMapToResponseWithImages() {
        Product product = createProductWithImages();

        ProductResponse response = mapper.toResponse(product);

        assertNotNull(response);
        assertEquals(1L, response.id());
        assertEquals("Nike", response.name());
        assertEquals("desc", response.description());
        assertEquals(BigDecimal.valueOf(100.0), response.price());
        assertEquals("Nike", response.brand());
        assertEquals("Category", response.category());
        assertEquals(2, response.images().size());
        assertTrue(response.images().contains("url1"));
        assertTrue(response.images().contains("url2"));
    }

    @Test
    void shouldReturnEmptyImagesWhenNull() {
        Product product = new Product();
        product.setId(1L);
        product.setName("Test");
        product.setImages(null);

        ProductResponse response = mapper.toResponse(product);

        assertNotNull(response.images());
        assertTrue(response.images().isEmpty());
    }

    @Test
    void shouldReturnEmptyImagesWhenEmptyList() {
        Product product = new Product();
        product.setId(1L);
        product.setName("Test");
        product.setImages(new ArrayList<>());

        ProductResponse response = mapper.toResponse(product);

        assertNotNull(response.images());
        assertTrue(response.images().isEmpty());
    }

    @Test
    void shouldMapCategoryNameToResponse() {
        Product product = new Product();
        product.setId(1L);
        product.setName("Test");

        Category category = new Category();
        category.setId(1L);
        category.setName("Rackets");
        product.setCategory(category);

        ProductResponse response = mapper.toResponse(product);

        assertEquals("Rackets", response.category());
    }

    @Test
    void shouldReturnNullCategoryWhenCategoryIsNull() {
        Product product = new Product();
        product.setId(1L);
        product.setName("Test");
        product.setCategory(null);

        ProductResponse response = mapper.toResponse(product);

        assertNull(response.category());
    }

    // ==================== toCard ====================

    @Test
    void shouldMapToCardWithFirstImage() {
        Product product = createProductWithImages();

        ProductCardResponse card = mapper.toCard(product);

        assertNotNull(card);
        assertEquals("url1", card.mainImage()); // первое изображение
    }

    @Test
    void shouldReturnNullMainImageWhenImagesNull() {
        Product product = new Product();
        product.setId(1L);
        product.setName("Test");
        product.setImages(null);

        ProductCardResponse card = mapper.toCard(product);

        assertNull(card.mainImage());
    }

    @Test
    void shouldReturnNullMainImageWhenImagesEmpty() {
        Product product = new Product();
        product.setId(1L);
        product.setName("Test");
        product.setImages(new ArrayList<>());

        ProductCardResponse card = mapper.toCard(product);

        assertNull(card.mainImage());
    }

    // ==================== updateProduct ====================

    @Test
    void shouldUpdateProduct() {
        Product product = new Product();
        product.setId(1L);
        product.setName("Old");
        product.setDescription("Old desc");
        product.setPrice(BigDecimal.valueOf(50.0));
        product.setCreatedAt(LocalDateTime.now());
        product.setUpdatedAt(LocalDateTime.now());

        UpdateProductRequest request = UpdateProductRequest.builder()
                .name("New")
                .description("New desc")
                .price(BigDecimal.valueOf(100.0))
                .brand("Nike")
                .stock(20)
                .categoryId(2L)
                .images(List.of("new_url"))
                .build();

        mapper.updateProduct(request, product);

        assertEquals("New", product.getName());
        assertEquals("New desc", product.getDescription());
        assertEquals(BigDecimal.valueOf(100.0), product.getPrice());
        assertEquals("Nike", product.getBrand());
        assertEquals(20, product.getStock());

        // игнорируемые поля не должны измениться
        assertEquals(1L, product.getId());
        assertNotNull(product.getCreatedAt());
        assertNull(product.getCategory()); // ignore = true
        assertTrue(product.getImages() == null || product.getImages().isEmpty()); // ignore = true
    }

    @Test
    void shouldUpdateOnlyNonNullFields() {
        Product product = new Product();
        product.setName("Old");
        product.setDescription("Old desc");
        product.setPrice(BigDecimal.valueOf(50.0));

        UpdateProductRequest request = UpdateProductRequest.builder()
                .name("New")            // только имя
                .description(null)      // null — не обновляем
                .price(null)            // null — не обновляем
                .build();

        mapper.updateProduct(request, product);

        assertEquals("New", product.getName());
        assertEquals("Old desc", product.getDescription()); // не изменилось
        assertEquals(BigDecimal.valueOf(50.0), product.getPrice()); // не изменилось
    }

    @Test
    void shouldNotUpdateWhenAllFieldsNull() {
        Product product = new Product();
        product.setName("Old");
        product.setDescription("Old desc");

        UpdateProductRequest request = UpdateProductRequest.builder().build();

        mapper.updateProduct(request, product);

        assertEquals("Old", product.getName());
        assertEquals("Old desc", product.getDescription());
    }

    // ==================== helper ====================

    private Product createProductWithImages() {
        Product product = new Product();
        product.setId(1L);
        product.setName("Nike");
        product.setDescription("desc");
        product.setPrice(BigDecimal.valueOf(100.0));
        product.setBrand("Nike");
        product.setStock(10);

        Category category = new Category();
        category.setId(1L);
        category.setName("Category");
        product.setCategory(category);

        ProductImage img1 = new ProductImage();
        img1.setUrl("url1");

        ProductImage img2 = new ProductImage();
        img2.setUrl("url2");

        product.setImages(List.of(img1, img2));

        return product;
    }
}