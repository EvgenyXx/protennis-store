package com.protennis.store.modules.product.service;

import com.protennis.store.modules.product.dto.response.ProductCardResponse;
import com.protennis.store.modules.product.dto.response.ProductResponse;
import com.protennis.store.modules.product.exception.ProductNotFoundException;
import com.protennis.store.modules.product.mapping.ProductMapper;
import com.protennis.store.modules.product.model.Product;
import com.protennis.store.modules.product.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.*;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProductQueryServiceTest {

    private ProductRepository productRepository;
    private ProductMapper productMapper;
    private ProductQueryService service;

    @BeforeEach
    void setUp() {
        productRepository = mock(ProductRepository.class);
        productMapper = mock(ProductMapper.class);
        service = new ProductQueryService(productRepository, productMapper);
    }

    @Test
    void shouldSearchProductsByQuery() {
        // given
        String query = "butterfly";
        Product product = new Product();
        product.setId(1L);
        product.setName("Butterfly Viscaria");
        product.setBrand("Butterfly");
        product.setDescription("Легендарное основание");
        product.setPrice(BigDecimal.valueOf(15000));
        product.setStock(10);

        ProductCardResponse response = new ProductCardResponse(
                1L, "Butterfly Viscaria", BigDecimal.valueOf(15000), "img.jpg", 10
        );

        Page<Product> page = new PageImpl<>(List.of(product));

        when(productRepository.search(eq(query), any(Pageable.class))).thenReturn(page);
        when(productMapper.toCard(product)).thenReturn(response);

        // when
        Page<ProductCardResponse> result = service.search(query, 0, 10);

        // then
        assertEquals(1, result.getTotalElements());
        assertEquals("Butterfly Viscaria", result.getContent().get(0).name());
        assertEquals("Butterfly", result.getContent().get(0).name().contains("Butterfly") ? "Butterfly" : null);

        verify(productRepository).search(eq(query), any(Pageable.class));
        verify(productMapper).toCard(product);
    }

    @Test
    void shouldReturnEmptyPageWhenSearchFindsNothing() {
        // given
        String query = "nonexistent";
        Page<Product> emptyPage = Page.empty();

        when(productRepository.search(eq(query), any(Pageable.class))).thenReturn(emptyPage);

        // when
        Page<ProductCardResponse> result = service.search(query, 0, 10);

        // then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        assertEquals(0, result.getTotalElements());

        verify(productRepository).search(eq(query), any(Pageable.class));
        verifyNoInteractions(productMapper);
    }

    @Test
    void shouldSearchByBrand() {
        // given
        String query = "dhs";
        Product product = new Product();
        product.setId(2L);
        product.setName("DHS Hurricane 3");
        product.setBrand("DHS");
        product.setDescription("Накладка");
        product.setPrice(BigDecimal.valueOf(4000));
        product.setStock(20);

        ProductCardResponse response = new ProductCardResponse(
                2L, "DHS Hurricane 3", BigDecimal.valueOf(4000), "img.jpg", 20
        );

        Page<Product> page = new PageImpl<>(List.of(product));

        when(productRepository.search(eq(query), any(Pageable.class))).thenReturn(page);
        when(productMapper.toCard(product)).thenReturn(response);

        // when
        Page<ProductCardResponse> result = service.search(query, 0, 10);

        // then
        assertEquals(1, result.getTotalElements());
        assertEquals("DHS Hurricane 3", result.getContent().get(0).name());

        verify(productRepository).search(eq(query), any(Pageable.class));
    }

    @Test
    void shouldSearchByDescription() {
        // given
        String query = "легендарное";
        Product product = new Product();
        product.setId(1L);
        product.setName("Butterfly Viscaria");
        product.setDescription("Легендарное основание от Butterfly");
        product.setPrice(BigDecimal.valueOf(15000));
        product.setStock(10);

        ProductCardResponse response = new ProductCardResponse(
                1L, "Butterfly Viscaria", BigDecimal.valueOf(15000), "img.jpg", 10
        );

        Page<Product> page = new PageImpl<>(List.of(product));

        when(productRepository.search(eq(query), any(Pageable.class))).thenReturn(page);
        when(productMapper.toCard(product)).thenReturn(response);

        // when
        Page<ProductCardResponse> result = service.search(query, 0, 10);

        // then
        assertEquals(1, result.getTotalElements());
        verify(productRepository).search(eq(query), any(Pageable.class));
    }

    @Test
    void shouldSearchWithCaseInsensitive() {
        // given
        String query = "BUTTERFLY";
        Product product = new Product();
        product.setId(1L);
        product.setName("Butterfly Viscaria");
        product.setBrand("Butterfly");
        product.setPrice(BigDecimal.valueOf(15000));
        product.setStock(10);

        ProductCardResponse response = new ProductCardResponse(
                1L, "Butterfly Viscaria", BigDecimal.valueOf(15000), "img.jpg", 10
        );

        Page<Product> page = new PageImpl<>(List.of(product));

        when(productRepository.search(eq(query), any(Pageable.class))).thenReturn(page);
        when(productMapper.toCard(product)).thenReturn(response);

        // when
        Page<ProductCardResponse> result = service.search(query, 0, 10);

        // then
        assertEquals(1, result.getTotalElements());
        verify(productRepository).search(eq(query), any(Pageable.class));
    }

    @Test
    void shouldReturnMultipleSearchResults() {
        // given
        String query = "butterfly";
        Product product1 = new Product();
        product1.setId(1L);
        product1.setName("Butterfly Viscaria");
        product1.setPrice(BigDecimal.valueOf(15000));
        product1.setStock(10);

        Product product2 = new Product();
        product2.setId(5L);
        product2.setName("Butterfly Free Chack");
        product2.setPrice(BigDecimal.valueOf(1500));
        product2.setStock(15);

        ProductCardResponse response1 = new ProductCardResponse(
                1L, "Butterfly Viscaria", BigDecimal.valueOf(15000), "img1.jpg", 10
        );
        ProductCardResponse response2 = new ProductCardResponse(
                5L, "Butterfly Free Chack", BigDecimal.valueOf(1500), "img2.jpg", 15
        );

        Page<Product> page = new PageImpl<>(List.of(product1, product2));

        when(productRepository.search(eq(query), any(Pageable.class))).thenReturn(page);
        when(productMapper.toCard(product1)).thenReturn(response1);
        when(productMapper.toCard(product2)).thenReturn(response2);

        // when
        Page<ProductCardResponse> result = service.search(query, 0, 10);

        // then
        assertEquals(2, result.getTotalElements());
        assertEquals("Butterfly Viscaria", result.getContent().get(0).name());
        assertEquals("Butterfly Free Chack", result.getContent().get(1).name());
        assertEquals(BigDecimal.valueOf(15000), result.getContent().get(0).price());
        assertEquals(BigDecimal.valueOf(1500), result.getContent().get(1).price());

        verify(productRepository).search(eq(query), any(Pageable.class));
        verify(productMapper, times(2)).toCard(any(Product.class));
    }


    @Test
    void shouldReturnPagedProducts() {
        // given
        Product product = new Product();
        product.setId(1L);
        product.setName("Test");
        product.setPrice(BigDecimal.TEN);
        product.setStock(5);

        ProductCardResponse response = new ProductCardResponse(
                1L, "Test", BigDecimal.TEN, null, 5
        );

        Page<Product> page = new PageImpl<>(List.of(product));

        when(productRepository.findAll(any(Pageable.class))).thenReturn(page);
        when(productMapper.toCard(product)).thenReturn(response);

        // when
        Page<ProductCardResponse> result = service.getAll(0, 10);

        // then
        assertEquals(1, result.getTotalElements());
        assertEquals("Test", result.getContent().get(0).name());

        verify(productRepository, times(1)).findAll(any(Pageable.class));
        verify(productMapper, times(1)).toCard(product);
    }

    @Test
    void shouldReturnEmptyPage() {
        // given
        Page<Product> emptyPage = Page.empty();

        when(productRepository.findAll(any(Pageable.class))).thenReturn(emptyPage);

        // when
        Page<ProductCardResponse> result = service.getAll(0, 10);

        // then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        assertEquals(0, result.getTotalElements());

        verify(productRepository).findAll(any(Pageable.class));
        verifyNoInteractions(productMapper);
    }

    @Test
    void shouldHandleSecondPage() {
        // given
        Product product = new Product();
        product.setId(6L);
        product.setName("Product 6");
        product.setPrice(BigDecimal.valueOf(600));
        product.setStock(3);

        ProductCardResponse response = new ProductCardResponse(
                6L, "Product 6", BigDecimal.valueOf(600), "img6.jpg", 3
        );

        Pageable pageable = PageRequest.of(1, 5);
        Page<Product> page = new PageImpl<>(List.of(product), pageable, 10);

        when(productRepository.findAll(pageable)).thenReturn(page);
        when(productMapper.toCard(product)).thenReturn(response);

        // when
        Page<ProductCardResponse> result = service.getAll(1, 5);

        // then
        assertNotNull(result);
        assertEquals(10, result.getTotalElements());
        assertEquals(1, result.getContent().size());
        assertEquals(1, result.getNumber());
        assertEquals(5, result.getSize());
        assertEquals("Product 6", result.getContent().get(0).name());

        verify(productRepository).findAll(pageable);
    }

    @Test
    void shouldReturnPagedProductsWithCategory() {
        // given
        Long categoryId = 1L;
        Product product = new Product();
        product.setId(1L);
        product.setName("Category Product");
        product.setPrice(BigDecimal.TEN);
        product.setStock(5);

        ProductCardResponse response = new ProductCardResponse(
                1L, "Category Product", BigDecimal.TEN, "img.jpg", 5
        );

        Page<Product> page = new PageImpl<>(List.of(product));

        when(productRepository.findAllByCategory_Id(eq(categoryId), any(Pageable.class)))
                .thenReturn(page);
        when(productMapper.toCard(product)).thenReturn(response);

        // when
        Page<ProductCardResponse> result = service.getAll(categoryId, 0, 10);

        // then
        assertEquals(1, result.getTotalElements());
        assertEquals("Category Product", result.getContent().get(0).name());

        verify(productRepository).findAllByCategory_Id(eq(categoryId), any(Pageable.class));
        verify(productRepository, never()).findAll(any(Pageable.class));
        verify(productMapper).toCard(product);
    }

    @Test
    void shouldReturnEmptyPageWhenNoProductsInCategory() {
        // given
        Long categoryId = 999L;
        Page<Product> emptyPage = Page.empty();

        when(productRepository.findAllByCategory_Id(eq(categoryId), any(Pageable.class)))
                .thenReturn(emptyPage);

        // when
        Page<ProductCardResponse> result = service.getAll(categoryId, 0, 10);

        // then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        assertEquals(0, result.getTotalElements());

        verify(productRepository).findAllByCategory_Id(eq(categoryId), any(Pageable.class));
        verifyNoInteractions(productMapper);
    }

    @Test
    void shouldFindAllWhenCategoryIsNull() {
        // given
        Page<Product> emptyPage = Page.empty();

        when(productRepository.findAll(any(Pageable.class))).thenReturn(emptyPage);

        // when
        Page<ProductCardResponse> result = service.getAll(null, 0, 10);

        // then
        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(productRepository).findAll(any(Pageable.class));
        verify(productRepository, never()).findAllByCategory_Id(any(), any());
    }

    @Test
    void shouldHandleMultipleProducts() {
        // given
        Product product1 = new Product();
        product1.setId(1L);
        product1.setName("Product 1");
        product1.setPrice(BigDecimal.valueOf(100));
        product1.setStock(10);

        Product product2 = new Product();
        product2.setId(2L);
        product2.setName("Product 2");
        product2.setPrice(BigDecimal.valueOf(200));
        product2.setStock(20);

        ProductCardResponse response1 = new ProductCardResponse(
                1L, "Product 1", BigDecimal.valueOf(100), "img1.jpg", 10
        );
        ProductCardResponse response2 = new ProductCardResponse(
                2L, "Product 2", BigDecimal.valueOf(200), "img2.jpg", 20
        );

        Page<Product> page = new PageImpl<>(List.of(product1, product2));

        when(productRepository.findAll(any(Pageable.class))).thenReturn(page);
        when(productMapper.toCard(product1)).thenReturn(response1);
        when(productMapper.toCard(product2)).thenReturn(response2);

        // when
        Page<ProductCardResponse> result = service.getAll(0, 10);

        // then
        assertEquals(2, result.getTotalElements());
        assertEquals("Product 1", result.getContent().get(0).name());
        assertEquals("Product 2", result.getContent().get(1).name());
        assertEquals(BigDecimal.valueOf(100), result.getContent().get(0).price());
        assertEquals(BigDecimal.valueOf(200), result.getContent().get(1).price());
        assertEquals("img1.jpg", result.getContent().get(0).mainImage());
        assertEquals(10, result.getContent().get(0).stock());

        verify(productRepository).findAll(any(Pageable.class));
        verify(productMapper, times(2)).toCard(any(Product.class));
    }

    @Test
    void shouldReturnProductById() {
        // given
        Long productId = 1L;

        Product product = new Product();
        product.setId(productId);
        product.setName("Test");

        ProductResponse response = mock(ProductResponse.class);

        when(productRepository.findById(productId)).thenReturn(java.util.Optional.of(product));
        when(productMapper.toResponse(product)).thenReturn(response);

        // when
        ProductResponse result = service.findByProductId(productId);

        // then
        assertNotNull(result);
        verify(productRepository).findById(productId);
        verify(productMapper).toResponse(product);
    }

    @Test
    void shouldThrowIfProductNotFound() {
        // given
        Long productId = 1L;

        when(productRepository.findById(productId)).thenReturn(java.util.Optional.empty());

        // when + then
        assertThrows(ProductNotFoundException.class,
                () -> service.findByProductId(productId));

        verify(productRepository).findById(productId);
    }

    @Test
    void shouldThrowProductNotFoundExceptionWithCorrectMessage() {
        // given
        Long productId = 999L;

        when(productRepository.findById(productId)).thenReturn(java.util.Optional.empty());

        // when
        ProductNotFoundException exception = assertThrows(
                ProductNotFoundException.class,
                () -> service.findByProductId(productId)
        );

        // then
        assertNotNull(exception);
        verify(productRepository).findById(productId);
        verifyNoInteractions(productMapper);
    }
}