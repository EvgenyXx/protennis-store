package com.protennis.store.modules.product.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
@Schema(description = "Ответ с загруженными изображениями")
public class ImageUploadResponse {

    @Schema(description = "Список URL загруженных изображений")
    private List<String> urls;
}