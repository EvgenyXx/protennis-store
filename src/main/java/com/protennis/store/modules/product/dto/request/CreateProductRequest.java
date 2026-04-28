package com.protennis.store.modules.product.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Запрос на создание товара")
public class CreateProductRequest {

    @NotBlank
    @Size(min = 2, max = 255)
    private String name;

    @Size(max = 1000)
    private String description;

    @NotNull
    @DecimalMin(value = "0.0", inclusive = false)
    @Digits(integer = 10, fraction = 2)
    private BigDecimal price;

    @Size(max = 100)
    private String brand;

    @Schema(description = "ID категории", example = "1")
    @NotNull(message = "CategoryId is required")
    private Long categoryId;

    @NotNull
    @Min(0)
    private Integer stock;

    private List<String> images;

    private Map<String, String> specifications;
}