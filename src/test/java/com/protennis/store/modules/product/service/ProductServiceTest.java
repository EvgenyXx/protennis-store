package com.protennis.store.modules.product.service;

import com.protennis.store.modules.product.dto.request.CreateProductRequest;
import com.protennis.store.modules.product.dto.request.UpdateProductRequest;
import com.protennis.store.modules.product.dto.response.ProductResponse;
import com.protennis.store.modules.product.exception.ProductNameAlreadyExistsException;
import com.protennis.store.modules.product.exception.ProductNotFoundException;
import com.protennis.store.modules.product.mapping.ProductMapper;
import com.protennis.store.modules.product.model.Product;
import com.protennis.store.modules.product.model.Category;
import com.protennis.store.modules.product.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private ProductMapper mapper;

    @Mock
    private ProductImageService productImageService;

    @Mock
    private CategoryQueryService categoryQueryService;

    @InjectMocks
    private ProductService service;

    // Вспомогательные методы для создания ProductResponse
    private ProductResponse createResponse(Long id, String name, BigDecimal price,
                                           String brand, String category, String description,
                                           Integer stock, List<String> images, Map<String, String> specs) {
        return new ProductResponse(id, name, price, brand, category, description, stock, images, specs);
    }

    private ProductResponse createResponse(Long id, String name, BigDecimal price,
                                           String brand, String category, String description,
                                           List<String> images) {
        return new ProductResponse(id, name, price, brand, category, description, null, images, null);
    }

    @Test
    void removeImage_success() {
        Long productId = 1L;
        Long imageId = 10L;

        Product product = new Product();
        product.setId(productId);

        when(productRepository.findById(productId))
                .thenReturn(Optional.of(product));

        service.removeImage(productId, imageId);

        verify(productImageService).removeImage(product, imageId);
    }

    @Test
    void removeImage_productNotFound_shouldThrow() {
        Long productId = 1L;
        Long imageId = 10L;

        when(productRepository.findById(productId))
                .thenReturn(Optional.empty());

        assertThrows(ProductNotFoundException.class,
                () -> service.removeImage(productId, imageId));

        verifyNoInteractions(productImageService);
    }

    @Test
    void updateProduct_shouldNotUpdateImages_whenNull() {
        Long id = 1L;

        UpdateProductRequest request = new UpdateProductRequest();
        request.setName("Updated");

        Product product = new Product();
        product.setId(id);
        product.setName("Old");

        Product saved = new Product();
        saved.setId(id);

        when(productRepository.findById(id)).thenReturn(Optional.of(product));
        when(productRepository.existsByName("Updated")).thenReturn(false);
        when(productRepository.save(product)).thenReturn(saved);
        when(mapper.toResponse(saved)).thenReturn(
                createResponse(id, "Updated", null, null, null, null, List.of())
        );

        service.updateProduct(id, request);

        verify(productImageService, never()).attachImages(any(), any());
    }

    @Test
    void updateProduct_duplicateName_shouldThrow() {
        Long id = 1L;

        UpdateProductRequest request = new UpdateProductRequest();
        request.setName("Nike");

        Product product = new Product();
        product.setId(id);
        product.setName("Old");

        when(productRepository.findById(id)).thenReturn(Optional.of(product));
        when(productRepository.existsByName("Nike")).thenReturn(true);

        assertThrows(ProductNameAlreadyExistsException.class,
                () -> service.updateProduct(id, request));

        verify(productRepository).findById(id);
        verify(productRepository).existsByName("Nike");
        verifyNoInteractions(mapper, productImageService);
    }

    @Test
    void updateProduct_notFound_shouldThrow() {
        Long id = 1L;

        UpdateProductRequest request = new UpdateProductRequest();

        when(productRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(ProductNotFoundException.class,
                () -> service.updateProduct(id, request));

        verify(productRepository).findById(id);
        verifyNoInteractions(mapper, productImageService);
    }

    @Test
    void updateProduct_success() {
        Long id = 1L;

        UpdateProductRequest request = new UpdateProductRequest();
        request.setName("Updated");
        request.setImages(List.of("img1.jpg"));

        Product product = new Product();
        product.setId(id);
        product.setName("Old");

        Product saved = new Product();
        saved.setId(id);
        saved.setName("Updated");

        ProductResponse response = createResponse(id, "Updated", null, null, null, null, List.of());

        when(productRepository.findById(id)).thenReturn(Optional.of(product));
        when(productRepository.existsByName("Updated")).thenReturn(false);
        when(productRepository.save(product)).thenReturn(saved);
        when(mapper.toResponse(saved)).thenReturn(response);

        ProductResponse result = service.updateProduct(id, request);

        assertEquals("Updated", result.name());

        verify(mapper).updateProduct(request, product);
        verify(productImageService).attachImages(product, request.getImages());
        verify(productRepository).save(product);
    }

    @Test
    void updateProduct_shouldUpdateCategory_whenProvided() {
        Long id = 1L;
        Long newCategoryId = 2L;

        UpdateProductRequest request = new UpdateProductRequest();
        request.setCategoryId(newCategoryId);

        Product product = new Product();
        product.setId(id);
        product.setName("Old");

        Category oldCategory = new Category();
        oldCategory.setId(1L);
        product.setCategory(oldCategory);

        Category newCategory = new Category();
        newCategory.setId(newCategoryId);
        newCategory.setName("Мячи");

        Product saved = new Product();
        saved.setId(id);

        when(productRepository.findById(id)).thenReturn(Optional.of(product));
        when(categoryQueryService.findById(newCategoryId)).thenReturn(newCategory);
        when(productRepository.save(product)).thenReturn(saved);
        when(mapper.toResponse(saved)).thenReturn(
                createResponse(id, "Old", null, null, "Мячи", null, List.of())
        );

        ProductResponse result = service.updateProduct(id, request);

        assertEquals("Мячи", result.category());
        verify(categoryQueryService).findById(newCategoryId);
        verify(productRepository).save(product);
    }

    @Test
    void updateProduct_shouldNotUpdateCategory_whenNull() {
        Long id = 1L;

        UpdateProductRequest request = new UpdateProductRequest();
        request.setName("Updated");
        request.setCategoryId(null);

        Product product = new Product();
        product.setId(id);
        product.setName("Old");

        Category existingCategory = new Category();
        existingCategory.setId(1L);
        existingCategory.setName("Ракетки");
        product.setCategory(existingCategory);

        Product saved = new Product();
        saved.setId(id);

        when(productRepository.findById(id)).thenReturn(Optional.of(product));
        when(productRepository.existsByName("Updated")).thenReturn(false);
        when(productRepository.save(product)).thenReturn(saved);
        when(mapper.toResponse(saved)).thenReturn(
                createResponse(id, "Updated", null, null, "Ракетки", null, List.of())
        );

        ProductResponse result = service.updateProduct(id, request);

        assertEquals("Ракетки", result.category());
        verify(categoryQueryService, never()).findById(any());
    }

    @Test
    void updateProduct_shouldUpdateName_whenSameName() {
        Long id = 1L;

        UpdateProductRequest request = new UpdateProductRequest();
        request.setName("Old");

        Product product = new Product();
        product.setId(id);
        product.setName("Old");

        Product saved = new Product();
        saved.setId(id);
        saved.setName("Old");

        when(productRepository.findById(id)).thenReturn(Optional.of(product));
        when(productRepository.save(product)).thenReturn(saved);
        when(mapper.toResponse(saved)).thenReturn(
                createResponse(id, "Old", null, null, null, null, List.of())
        );

        ProductResponse result = service.updateProduct(id, request);

        assertEquals("Old", result.name());
        verify(productRepository, never()).existsByName(any());
    }

    @Test
    void createProduct_success() {
        CreateProductRequest request = CreateProductRequest.builder()
                .name("Nike")
                .price(BigDecimal.valueOf(100))
                .stock(10)
                .categoryId(1L)
                .images(List.of("img1.jpg"))
                .build();

        Product product = new Product();

        Category category = new Category();
        category.setId(1L);
        category.setName("Ракетки");

        Product savedProduct = new Product();
        savedProduct.setId(1L);
        savedProduct.setName("Nike");
        savedProduct.setCategory(category);

        ProductResponse response = createResponse(1L, "Nike", BigDecimal.valueOf(100), null, "Ракетки", null, List.of("img1.jpg"));

        when(productRepository.existsByName("Nike")).thenReturn(false);
        when(categoryQueryService.findById(1L)).thenReturn(category);
        when(mapper.toEntity(request)).thenReturn(product);
        when(productRepository.save(product)).thenReturn(savedProduct);
        when(mapper.toResponse(savedProduct)).thenReturn(response);

        ProductResponse result = service.createProduct(request);

        assertEquals(1L, result.id());
        assertEquals("Nike", result.name());
        assertEquals("Ракетки", result.category());

        verify(productRepository).existsByName("Nike");
        verify(categoryQueryService).findById(1L);
        verify(productImageService).attachImages(product, request.getImages());
        verify(productRepository).save(product);
        verify(mapper).toResponse(savedProduct);
    }

    @Test
    void createProduct_duplicateName_shouldThrow() {
        CreateProductRequest request = CreateProductRequest.builder()
                .name("Nike")
                .categoryId(1L)
                .build();

        when(productRepository.existsByName("Nike")).thenReturn(true);

        assertThrows(ProductNameAlreadyExistsException.class,
                () -> service.createProduct(request));

        verify(productRepository).existsByName("Nike");
        verifyNoInteractions(productImageService);
        verifyNoInteractions(categoryQueryService);
    }

    @Test
    void createProduct_withDescriptionAndBrand() {
        CreateProductRequest request = CreateProductRequest.builder()
                .name("Wilson Pro Staff")
                .description("Профессиональная теннисная ракетка")
                .price(BigDecimal.valueOf(15990))
                .brand("Wilson")
                .categoryId(1L)
                .stock(15)
                .images(List.of("img1.jpg", "img2.jpg"))
                .build();

        Product product = new Product();

        Category category = new Category();
        category.setId(1L);
        category.setName("Ракетки");

        Product savedProduct = new Product();
        savedProduct.setId(1L);

        ProductResponse response = createResponse(1L, "Wilson Pro Staff", BigDecimal.valueOf(15990), "Wilson", "Ракетки", "Профессиональная теннисная ракетка", List.of("img1.jpg", "img2.jpg"));

        when(productRepository.existsByName("Wilson Pro Staff")).thenReturn(false);
        when(categoryQueryService.findById(1L)).thenReturn(category);
        when(mapper.toEntity(request)).thenReturn(product);
        when(productRepository.save(product)).thenReturn(savedProduct);
        when(mapper.toResponse(savedProduct)).thenReturn(response);

        ProductResponse result = service.createProduct(request);

        assertNotNull(result);
        assertEquals("Wilson Pro Staff", result.name());
        assertEquals(BigDecimal.valueOf(15990), result.price());
        assertEquals("Wilson", result.brand());
        assertEquals("Ракетки", result.category());
        assertEquals("Профессиональная теннисная ракетка", result.description());
        assertEquals(2, result.images().size());

        verify(productImageService).attachImages(product, request.getImages());
    }

    @Test
    void createProduct_withNullImages() {
        CreateProductRequest request = CreateProductRequest.builder()
                .name("Nike")
                .price(BigDecimal.valueOf(100))
                .stock(10)
                .categoryId(1L)
                .images(null)
                .build();

        Product product = new Product();
        Category category = new Category();
        category.setId(1L);

        Product savedProduct = new Product();
        savedProduct.setId(1L);

        ProductResponse response = createResponse(1L, "Nike", BigDecimal.valueOf(100), null, null, null, null);

        when(productRepository.existsByName("Nike")).thenReturn(false);
        when(categoryQueryService.findById(1L)).thenReturn(category);
        when(mapper.toEntity(request)).thenReturn(product);
        when(productRepository.save(product)).thenReturn(savedProduct);
        when(mapper.toResponse(savedProduct)).thenReturn(response);

        ProductResponse result = service.createProduct(request);

        assertNotNull(result);
        assertEquals("Nike", result.name());

        verify(productImageService).attachImages(product, null);
    }
}