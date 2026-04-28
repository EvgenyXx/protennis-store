package com.protennis.store.modules.product.exception;

import com.protennis.store.common.global_exception.BaseException;
import org.springframework.http.HttpStatus;

public class InvalidImageFileException extends BaseException {

    public InvalidImageFileException(String message) {
        super(
                message,
                HttpStatus.BAD_REQUEST,
                "INVALID_IMAGE_FILE"
        );
    }
}