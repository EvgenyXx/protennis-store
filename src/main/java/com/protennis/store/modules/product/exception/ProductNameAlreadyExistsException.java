package com.protennis.store.modules.product.exception;

import com.protennis.store.common.global_exception.BaseException;
import org.springframework.http.HttpStatus;

public class ProductNameAlreadyExistsException extends BaseException {

    //todo описание ошибки на русском
    public ProductNameAlreadyExistsException(String productName) {
        super(
                "Product with name '" + productName + "' already exists",
                HttpStatus.CONFLICT,
                "PRODUCT_ALREADY_EXISTS"
        );
    }
}