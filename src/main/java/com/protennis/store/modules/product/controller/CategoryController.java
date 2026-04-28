package com.protennis.store.modules.product.controller;

import com.protennis.store.modules.product.api.CategoryApi;
import com.protennis.store.modules.product.dto.response.CategoryResponse;
import com.protennis.store.modules.product.service.CategoryQueryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(CategoryApi.BASE)
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Category Query", description = "API для получения категорий")
public class CategoryController {

    private final CategoryQueryService categoryQueryService;

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    @Operation(
            summary = "Получить все категории",
            description = "Возвращает список всех категорий товаров"
    )
    public List<CategoryResponse> getAll() {
        log.debug("GET /categories - fetching all categories");

        List<CategoryResponse> result = categoryQueryService.findAll();

        log.debug("Returned {} categories", result.size());
        return result;
    }
}