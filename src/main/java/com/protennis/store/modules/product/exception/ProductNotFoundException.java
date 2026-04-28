package com.protennis.store.modules.product.exception;

import com.protennis.store.common.global_exception.BaseException;
import org.springframework.http.HttpStatus;

public class ProductNotFoundException extends BaseException {

    public ProductNotFoundException(Long id) {
        super(
                "Товар не найден: " + id,
                HttpStatus.NOT_FOUND,
                "PRODUCT_NOT_FOUND"
        );
    }
}