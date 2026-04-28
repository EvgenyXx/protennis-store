package com.protennis.store.modules.product.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;

@Schema(description = "Товар для карточки каталога")
public record ProductCardResponse(
        @Schema(description = "ID товара", example = "1")
        Long id,

        @Schema(description = "Название товара", example = "Ракетка Wilson Pro Staff")
        String name,

        @Schema(description = "Цена", example = "15990.00")
        BigDecimal price,

        @Schema(description = "URL главного изображения", example = "/images/products/1.jpg")
        String mainImage,

        @Schema(description = "Остаток на складе", example = "12")
        Integer stock
) {}