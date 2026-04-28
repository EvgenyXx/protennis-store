package com.protennis.store.modules.product.exception;

import com.protennis.store.common.global_exception.BaseException;
import org.springframework.http.HttpStatus;

public class ImageStorageException extends BaseException {

    public ImageStorageException(String fileName) {
        super(
                "Ошибка сохранения файла: " + fileName,
                HttpStatus.INTERNAL_SERVER_ERROR,
                "IMAGE_UPLOAD_FAILED"
        );
    }
}