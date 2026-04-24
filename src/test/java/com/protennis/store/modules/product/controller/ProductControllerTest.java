package com.protennis.store.modules.product.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.protennis.store.modules.product.dto.CreateProductRequest;
import com.protennis.store.modules.product.dto.ProductResponse;
import com.protennis.store.modules.product.service.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProductController.class)
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProductService productService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void createProduct_success() throws Exception {
        CreateProductRequest request = CreateProductRequest.builder()
                .name("Nike")
                .price(BigDecimal.valueOf(100))
                .stock(10)
                .build();

        ProductResponse response = new ProductResponse(
                1L, "Nike", BigDecimal.valueOf(100), null, null, null
        );

        // 🔥 ВАЖНО: any(), а не конкретный объект
        when(productService.createProduct(any())).thenReturn(response);

        mockMvc.perform(post("/api/v1/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON)) // + проверка
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("Nike"));
    }

    @Test
    void createProduct_validationError() throws Exception {
        CreateProductRequest request = CreateProductRequest.builder()
                .name("") // invalid
                .price(BigDecimal.valueOf(100))
                .stock(10)
                .build();

        mockMvc.perform(post("/api/v1/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }
}