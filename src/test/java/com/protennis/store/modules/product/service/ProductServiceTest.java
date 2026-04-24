package com.protennis.store.modules.product.service;

import com.protennis.store.modules.product.dto.CreateProductRequest;
import com.protennis.store.modules.product.dto.ProductResponse;
import com.protennis.store.modules.product.mapping.ProductMapper;
import com.protennis.store.modules.product.model.Product;
import com.protennis.store.modules.product.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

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

    @InjectMocks
    private ProductService service;

    @Test
    void createProduct_success() {
        CreateProductRequest request = CreateProductRequest.builder()
                .name("Nike")
                .price(BigDecimal.valueOf(100))
                .stock(10)
                .images(List.of("img1.jpg"))
                .build();

        Product product = new Product();
        Product savedProduct = new Product();
        savedProduct.setId(1L);

        ProductResponse response = new ProductResponse(1L, "Nike", BigDecimal.valueOf(100), null, null, List.of("img1.jpg"));

        when(productRepository.existsByName("Nike")).thenReturn(false);
        when(mapper.toEntity(request)).thenReturn(product);
        when(productRepository.save(product)).thenReturn(savedProduct);
        when(mapper.toResponse(savedProduct)).thenReturn(response);

        ProductResponse result = service.createProduct(request);

        assertEquals(1L, result.id());

        verify(productRepository).existsByName("Nike");
        verify(productImageService).attachImages(product, request.getImages());
        verify(productRepository).save(product);
        verify(mapper).toResponse(savedProduct);
    }

    @Test
    void createProduct_duplicateName_shouldThrow() {
        CreateProductRequest request = CreateProductRequest.builder()
                .name("Nike")
                .build();

        when(productRepository.existsByName("Nike")).thenReturn(true);

        assertThrows(RuntimeException.class, () -> service.createProduct(request));

        verify(productRepository).existsByName("Nike");
        verifyNoMoreInteractions(productRepository);
        verifyNoInteractions(productImageService);
    }
}