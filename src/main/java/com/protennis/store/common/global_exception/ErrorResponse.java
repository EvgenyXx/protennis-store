package com.protennis.store.common.global_exception;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Builder
@Schema(description = "Ответ с ошибкой")
public class ErrorResponse {

    @Schema(description = "Сообщение об ошибке", example = "Validation error")
    private String message;

    @Schema(description = "Код ошибки", example = "VALIDATION_ERROR")
    private String errorCode;

    @Schema(description = "HTTP статус", example = "400")
    private int status;

    @Schema(description = "Время ошибки")
    private LocalDateTime timestamp;

    @Schema(description = "Список ошибок (для валидации)")
    private List<String> errors;
}