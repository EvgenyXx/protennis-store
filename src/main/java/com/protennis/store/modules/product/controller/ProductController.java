package com.protennis.store.modules.product.controller;

import com.protennis.store.modules.product.api.ProductApi;
import com.protennis.store.modules.product.dto.CreateProductRequest;
import com.protennis.store.modules.product.dto.ProductResponse;
import com.protennis.store.modules.product.service.ProductService;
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
@Tag(
        name = "Products",
        description = "Операции с товарами"
)
public class ProductController {

    private final ProductService productService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            summary = "Создать товар",
            description = """
                    Создает новый товар.

                    Ограничения:
                    - имя должно быть уникальным
                    - цена > 0
                    - stock >= 0
                    """
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Товар создан"),
            @ApiResponse(responseCode = "400", description = "Ошибка валидации"),
            @ApiResponse(responseCode = "409", description = "Товар уже существует")
    })
    public ProductResponse createProduct(
            @Valid @RequestBody CreateProductRequest request
    ) {
        return productService.createProduct(request);
    }
}