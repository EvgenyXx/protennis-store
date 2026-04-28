package com.protennis.store.modules.product.controller;

import com.protennis.store.modules.product.api.ProductApi;
import com.protennis.store.modules.product.dto.request.CreateProductRequest;
import com.protennis.store.modules.product.dto.response.ProductResponse;
import com.protennis.store.modules.product.service.ProductService;
import com.protennis.store.modules.product.dto.request.UpdateProductRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(ProductApi.BASE_PATH)
@RequiredArgsConstructor
@Tag(name = "Products", description = "Операции с товарами")
public class ProductController {

    private final ProductService productService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Создать товар")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Товар создан"),
            @ApiResponse(responseCode = "400", description = "Ошибка валидации"),
            @ApiResponse(responseCode = "409", description = "Товар уже существует")
    })
    public ProductResponse createProduct(@Valid @RequestBody CreateProductRequest request) {
        return productService.createProduct(request);
    }

    @PutMapping(ProductApi.ID_PATH)
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Обновить товар")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Товар обновлён"),
            @ApiResponse(responseCode = "400", description = "Ошибка валидации"),
            @ApiResponse(responseCode = "404", description = "Товар не найден"),
            @ApiResponse(responseCode = "409", description = "Имя уже занято")
    })
    public ProductResponse updateProduct(
            @PathVariable Long productId,
            @Valid @RequestBody UpdateProductRequest request
    ) {
        return productService.updateProduct(productId, request);
    }

    @DeleteMapping(ProductApi.DELETE_IMAGE)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Удалить изображение товара")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Изображение удалено"),
            @ApiResponse(responseCode = "404", description = "Товар или изображение не найдены")
    })
    public void deleteImage(
            @PathVariable Long productId,
            @PathVariable Long imageId
    ) {
        productService.removeImage(productId, imageId);
    }
}