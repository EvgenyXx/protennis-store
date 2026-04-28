package com.protennis.store.modules.product.controller;

import com.protennis.store.modules.product.dto.response.ProductCardResponse;
import com.protennis.store.modules.product.dto.response.ProductResponse;
import com.protennis.store.modules.product.exception.ProductNotFoundException;
import com.protennis.store.modules.product.service.ProductQueryService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Page;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProductQueryController.class)
class ProductQueryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProductQueryService productQueryService;

    @Test
    void shouldReturnPagedProducts() throws Exception {
        ProductCardResponse product = new ProductCardResponse(
                1L, "Test product", BigDecimal.valueOf(100), "image.jpg", 10
        );
        Page<ProductCardResponse> page = new PageImpl<>(List.of(product));

        when(productQueryService.getAll(isNull(), eq(0), eq(10))).thenReturn(page);

        mockMvc.perform(get("/api/v1/products")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].name").value("Test product"))
                .andExpect(jsonPath("$.content[0].price").value(100))
                .andExpect(jsonPath("$.content[0].stock").value(10));
    }

    @Test
    void shouldReturnNoContentWhenEmptyPage() throws Exception {
        Page<ProductCardResponse> emptyPage = Page.empty();
        when(productQueryService.getAll(isNull(), eq(0), eq(10))).thenReturn(emptyPage);

        mockMvc.perform(get("/api/v1/products")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));
    }

    @Test
    void shouldReturnPagedProductsWithCategory() throws Exception {
        Long categoryId = 1L;
        ProductCardResponse product = new ProductCardResponse(
                1L, "Category Product", BigDecimal.valueOf(200), "img.jpg", 5
        );
        Page<ProductCardResponse> page = new PageImpl<>(List.of(product));

        when(productQueryService.getAll(eq(categoryId), eq(0), eq(10))).thenReturn(page);

        mockMvc.perform(get("/api/v1/products")
                        .param("categoryId", "1")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].name").value("Category Product"))
                .andExpect(jsonPath("$.content[0].price").value(200));
    }

    @Test
    void shouldReturnNoContentWhenEmptyPageWithCategory() throws Exception {
        Long categoryId = 999L;
        Page<ProductCardResponse> emptyPage = Page.empty();
        when(productQueryService.getAll(eq(categoryId), eq(0), eq(10))).thenReturn(emptyPage);

        mockMvc.perform(get("/api/v1/products")
                        .param("categoryId", "999")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isNoContent());
    }

    @Test
    void shouldReturnBadRequestForInvalidPage() throws Exception {
        mockMvc.perform(get("/api/v1/products")
                        .param("page", "-1")
                        .param("size", "10"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturnBadRequestForInvalidSize() throws Exception {
        mockMvc.perform(get("/api/v1/products")
                        .param("page", "0")
                        .param("size", "0"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturnBadRequestForSizeTooLarge() throws Exception {
        mockMvc.perform(get("/api/v1/products")
                        .param("page", "0")
                        .param("size", "101"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturnProductById() throws Exception {
        Long productId = 1L;
        ProductResponse product = new ProductResponse(
                productId, "Test product", BigDecimal.valueOf(100),
                "Nike", "Rackets", "Good racket", 10, List.of("image.jpg"), null
        );

        when(productQueryService.findByProductId(productId)).thenReturn(product);

        mockMvc.perform(get("/api/v1/products/{productId}", productId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(productId))
                .andExpect(jsonPath("$.name").value("Test product"))
                .andExpect(jsonPath("$.price").value(100))
                .andExpect(jsonPath("$.brand").value("Nike"))
                .andExpect(jsonPath("$.category").value("Rackets"))
                .andExpect(jsonPath("$.description").value("Good racket"));
    }

    @Test
    void shouldReturn404IfProductNotFound() throws Exception {
        Long productId = 1L;
        when(productQueryService.findByProductId(productId))
                .thenThrow(new ProductNotFoundException(productId));

        mockMvc.perform(get("/api/v1/products/{productId}", productId))
                .andExpect(status().isNotFound());
    }
}