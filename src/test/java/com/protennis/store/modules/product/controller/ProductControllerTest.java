package com.protennis.store.modules.product.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.protennis.store.modules.product.dto.request.CreateProductRequest;
import com.protennis.store.modules.product.dto.request.UpdateProductRequest;
import com.protennis.store.modules.product.dto.response.ProductResponse;
import com.protennis.store.modules.product.exception.ProductNotFoundException;
import com.protennis.store.modules.product.exception.ProductNameAlreadyExistsException;
import com.protennis.store.modules.product.service.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProductController.class)
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProductService productService;

    @Autowired
    private ObjectMapper objectMapper;

    // Вспомогательный метод
    private ProductResponse createResponse(Long id, String name, BigDecimal price,
                                           String brand, String category, String description,
                                           Integer stock, List<String> images, Map<String, String> specs) {
        return new ProductResponse(id, name, price, brand, category, description, stock, images, specs);
    }

    // ========== CREATE ==========

    @Test
    void createProduct_success() throws Exception {
        CreateProductRequest request = CreateProductRequest.builder()
                .name("Nike").price(BigDecimal.valueOf(100)).stock(10).categoryId(1L).build();

        ProductResponse response = createResponse(1L, "Nike", BigDecimal.valueOf(100),
                null, null, null, 10, List.of(), null);
        when(productService.createProduct(any())).thenReturn(response);

        mockMvc.perform(post("/api/v1/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("Nike"));
    }

    @Test
    void createProduct_validationError() throws Exception {
        CreateProductRequest request = CreateProductRequest.builder()
                .name("").price(BigDecimal.valueOf(100)).stock(10).categoryId(1L).build();

        mockMvc.perform(post("/api/v1/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createProduct_duplicateName() throws Exception {
        CreateProductRequest request = CreateProductRequest.builder()
                .name("Nike").price(BigDecimal.valueOf(100)).stock(10).categoryId(1L).build();

        when(productService.createProduct(any())).thenThrow(new ProductNameAlreadyExistsException("Nike"));

        mockMvc.perform(post("/api/v1/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict());
    }

    // ========== UPDATE ==========

    @Test
    void updateProduct_success() throws Exception {
        Long productId = 1L;
        UpdateProductRequest request = new UpdateProductRequest();
        request.setName("Updated");
        request.setPrice(BigDecimal.valueOf(200));

        ProductResponse response = createResponse(productId, "Updated", BigDecimal.valueOf(200),
                "Wilson", "Ракетки", "Описание", 5, List.of("img1.jpg"), null);
        when(productService.updateProduct(eq(productId), any())).thenReturn(response);

        mockMvc.perform(put("/api/v1/products/{productId}", productId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated"))
                .andExpect(jsonPath("$.price").value(200));
    }

    @Test
    void updateProduct_validationError() throws Exception {
        Long productId = 1L;
        UpdateProductRequest request = new UpdateProductRequest();
        request.setName("");

        mockMvc.perform(put("/api/v1/products/{productId}", productId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateProduct_notFound() throws Exception {
        Long productId = 999L;
        UpdateProductRequest request = new UpdateProductRequest();
        request.setName("Updated");

        when(productService.updateProduct(eq(productId), any())).thenThrow(new ProductNotFoundException(productId));

        mockMvc.perform(put("/api/v1/products/{productId}", productId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());
    }

    @Test
    void updateProduct_duplicateName() throws Exception {
        Long productId = 1L;
        UpdateProductRequest request = new UpdateProductRequest();
        request.setName("Nike");

        when(productService.updateProduct(eq(productId), any())).thenThrow(new ProductNameAlreadyExistsException("Nike"));

        mockMvc.perform(put("/api/v1/products/{productId}", productId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict());
    }

    @Test
    void updateProduct_withCategoryUpdate() throws Exception {
        Long productId = 1L;
        UpdateProductRequest request = new UpdateProductRequest();
        request.setCategoryId(2L);

        ProductResponse response = createResponse(productId, "Old", BigDecimal.valueOf(100),
                null, "Мячи", null, 10, List.of(), null);
        when(productService.updateProduct(eq(productId), any())).thenReturn(response);

        mockMvc.perform(put("/api/v1/products/{productId}", productId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.category").value("Мячи"));
    }

    @Test
    void updateProduct_withImagesUpdate() throws Exception {
        Long productId = 1L;
        UpdateProductRequest request = new UpdateProductRequest();
        request.setImages(List.of("img1.jpg", "img2.jpg"));

        ProductResponse response = createResponse(productId, "Old", BigDecimal.valueOf(100),
                null, null, null, 10, List.of("img1.jpg", "img2.jpg"), null);
        when(productService.updateProduct(eq(productId), any())).thenReturn(response);

        mockMvc.perform(put("/api/v1/products/{productId}", productId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.images.length()").value(2));
    }

    // ========== DELETE IMAGE ==========

    @Test
    void deleteImage_success() throws Exception {
        Long productId = 1L;
        Long imageId = 10L;

        mockMvc.perform(delete("/api/v1/products/{productId}/images/{imageId}", productId, imageId))
                .andExpect(status().isNoContent());

        verify(productService).removeImage(productId, imageId);
    }

    @Test
    void deleteImage_productNotFound() throws Exception {
        Long productId = 999L;
        Long imageId = 10L;

        doThrow(new ProductNotFoundException(productId)).when(productService).removeImage(productId, imageId);

        mockMvc.perform(delete("/api/v1/products/{productId}/images/{imageId}", productId, imageId))
                .andExpect(status().isNotFound());
    }
}