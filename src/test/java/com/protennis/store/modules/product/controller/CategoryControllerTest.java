package com.protennis.store.modules.product.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.protennis.store.modules.product.dto.response.CategoryResponse;
import com.protennis.store.modules.product.service.CategoryQueryService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CategoryController.class)
class CategoryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CategoryQueryService categoryQueryService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldReturnAllCategories() throws Exception {
        List<CategoryResponse> mockResponse = List.of(
                new CategoryResponse(1L, "Ракетки"),
                new CategoryResponse(2L, "Мячи")
        );

        when(categoryQueryService.findAll()).thenReturn(mockResponse);

        mockMvc.perform(get("/api/v1/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(2))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("Ракетки"))
                .andExpect(jsonPath("$[1].id").value(2))
                .andExpect(jsonPath("$[1].name").value("Мячи"));
    }

    @Test
    void shouldReturnEmptyListWhenNoCategories() throws Exception {
        when(categoryQueryService.findAll()).thenReturn(List.of());

        mockMvc.perform(get("/api/v1/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(0));
    }

    @Test
    void shouldReturn500WhenServiceThrowsException() throws Exception {
        when(categoryQueryService.findAll())
                .thenThrow(new RuntimeException("DB error"));

        mockMvc.perform(get("/api/v1/categories"))
                .andExpect(status().isInternalServerError());
    }
}