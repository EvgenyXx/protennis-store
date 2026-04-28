package com.protennis.store.modules.product.controller;

import com.protennis.store.modules.product.api.ImageApi;
import com.protennis.store.modules.product.dto.response.ImageUploadResponse;
import com.protennis.store.modules.product.service.ImageStorageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping(ImageApi.BASE_PATH)
@RequiredArgsConstructor
@Slf4j
@Tag(
        name = "Images",
        description = "Операции с изображениями"
)
public class ImageUploadController {

    private final ImageStorageService storageService;

    @PostMapping(ImageApi.UPLOAD)
    @ResponseStatus(HttpStatus.OK)
    @Operation(
            summary = "Загрузить изображения",
            description = "Загружает одно или несколько изображений и возвращает их URL"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Файлы успешно загружены"),
            @ApiResponse(responseCode = "400", description = "Ошибка валидации")
    })
    public ImageUploadResponse upload(
            @RequestParam("files") List<MultipartFile> files
    ) {
        if (files == null || files.isEmpty()) {
            throw new IllegalArgumentException("No files provided");
        }

        log.info("Uploading {} files", files.size());

        List<String> urls = files.stream()
                .map(storageService::upload)
                .toList();

        log.info("Uploaded {} files successfully", urls.size());

        return new ImageUploadResponse(urls);
    }

    // TODO: написать unit + integration тесты
}