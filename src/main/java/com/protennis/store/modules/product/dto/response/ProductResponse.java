package com.protennis.store.modules.product.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.util.List;

@Schema(description = "Ответ с данными товара")
public record ProductResponse(

        @Schema(description = "ID товара", example = "1")
        Long id,

        @Schema(description = "Название товара", example = "Nike Pro Racket")
        String name,

        @Schema(description = "Цена", example = "199.99")
        BigDecimal price,

        @Schema(description = "Бренд", example = "Nike")
        String brand,

        @Schema(description = "Категория", example = "Rackets")
        String category,

        @Schema(description = "Описание товара", example = "Профессиональная теннисная ракетка для продвинутых игроков")
        String description,

        @Schema(description = "Список изображений товара")
        List<String> images


) {}