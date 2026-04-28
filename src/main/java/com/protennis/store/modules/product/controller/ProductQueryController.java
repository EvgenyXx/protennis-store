package com.protennis.store.modules.product.controller;

import com.protennis.store.modules.product.api.ProductApi;
import com.protennis.store.modules.product.dto.response.ProductCardResponse;
import com.protennis.store.modules.product.dto.response.ProductResponse;
import com.protennis.store.modules.product.service.ProductQueryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.web.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@Validated
@Tag(name = "Product Query", description = "API для просмотра каталога товаров")
@RequestMapping(ProductApi.BASE_PATH)
public class ProductQueryController {

    private final ProductQueryService productQueryService;

    @GetMapping
    @Operation(summary = "Получить список товаров")
    public ResponseEntity<PagedModel<ProductCardResponse>> getAll(
            @Parameter(description = "ID категории", example = "1")
            @RequestParam(required = false) Long categoryId,

            @Parameter(description = "Номер страницы (начиная с 0)", example = "0")
            @RequestParam(defaultValue = "0") @Min(0) int page,

            @Parameter(description = "Количество элементов на странице", example = "10")
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size
    ) {
        Page<ProductCardResponse> result = productQueryService.getAll(categoryId, page, size);

        if (result.isEmpty()) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.ok(new PagedModel<>(result));
    }

    @GetMapping(ProductApi.PRODUCT_ID_PATH)
    @Operation(summary = "Получить товар по ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Товар найден"),
            @ApiResponse(responseCode = "404", description = "Товар не найден")
    })
    public ProductResponse getById(
            @Parameter(description = "ID товара", example = "1")
            @PathVariable Long productId
    ) {
        return productQueryService.findByProductId(productId);
    }

    @GetMapping(ProductApi.SEARCH_PATH)
    @Operation(summary = "Поиск товаров по названию, бренду или описанию")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Товары найдены"),
            @ApiResponse(responseCode = "204", description = "Ничего не найдено")
    })
    public ResponseEntity<PagedModel<ProductCardResponse>> search(
            @Parameter(description = "Поисковый запрос", example = "Butterfly", required = true)
            @RequestParam String query,

            @Parameter(description = "Номер страницы (начиная с 0)", example = "0")
            @RequestParam(defaultValue = "0") @Min(0) int page,

            @Parameter(description = "Количество элементов на странице", example = "10")
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size
    ) {
        Page<ProductCardResponse> result = productQueryService.search(query, page, size);

        if (result.isEmpty()) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.ok(new PagedModel<>(result));//todo тесты
    }
}