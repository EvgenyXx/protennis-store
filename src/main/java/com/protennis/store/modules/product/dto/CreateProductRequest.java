package com.protennis.store.modules.product.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Запрос на создание товара")
public class CreateProductRequest {

    @Schema(description = "Название товара", example = "Nike Pro Racket")
    @NotBlank(message = "Name is required")
    @Size(min = 2, max = 255, message = "Name must be between 2 and 255 characters")
    private String name;

    @Schema(description = "Описание товара", example = "Professional tennis racket")
    @Size(max = 1000, message = "Description must be less than 1000 characters")
    private String description;

    @Schema(description = "Цена товара", example = "199.99")
    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Price must be greater than 0")
    @Digits(integer = 10, fraction = 2, message = "Invalid price format")
    private BigDecimal price;

    @Schema(description = "Бренд", example = "Nike")
    @Size(max = 100, message = "Brand must be less than 100 characters")
    private String brand;

    @Schema(description = "Категория", example = "Rackets")
    @Size(max = 100, message = "Category must be less than 100 characters")
    private String category;

    @Schema(description = "Количество на складе", example = "10")
    @NotNull(message = "Stock is required")
    @Min(value = 0, message = "Stock cannot be negative")
    private Integer stock;

    private List<String> images;
}