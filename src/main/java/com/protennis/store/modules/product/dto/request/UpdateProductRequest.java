package com.protennis.store.modules.product.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
@Schema(description = "Запрос на обновление товара")
@Builder
@AllArgsConstructor    // ← ДОБАВЬ ЭТО
@NoArgsConstructor
public class UpdateProductRequest {

    @Size(min = 2, max = 255)
    @Pattern(regexp = "^(?!\\s*$).+")
    private String name;

    @Size(max = 1000)
    private String description;

    @DecimalMin(value = "0.01")
    private BigDecimal price;

    @Size(max = 255)
    private String brand;

    @Schema(description = "ID категории", example = "1")
    private Long categoryId;

    @Min(0)
    private Integer stock;

    private List<
            @NotBlank
                    String> images;

    private Map<String, String> specifications;//todo доделать свгер описание
}