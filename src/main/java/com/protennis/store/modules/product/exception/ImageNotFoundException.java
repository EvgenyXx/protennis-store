package com.protennis.store.modules.product.exception;

import com.protennis.store.common.global_exception.BaseException;
import org.springframework.http.HttpStatus;

public class ImageNotFoundException extends BaseException {

    public ImageNotFoundException(Long id) {
        super(
                "Фото не найден: " + id,
                HttpStatus.INTERNAL_SERVER_ERROR,
                "IMAGE_UPLOAD_FAILED"
        );
    }

}
