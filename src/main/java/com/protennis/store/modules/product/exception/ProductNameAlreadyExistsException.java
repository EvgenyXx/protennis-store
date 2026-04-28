package com.protennis.store.modules.product.exception;

import com.protennis.store.common.global_exception.BaseException;
import org.springframework.http.HttpStatus;

public class ProductNameAlreadyExistsException extends BaseException {

    public ProductNameAlreadyExistsException(String productName) {
        super(
                "Продукт с именем  '" + productName + "' уже используется",
                HttpStatus.CONFLICT,
                "PRODUCT_ALREADY_EXISTS"
        );
    }
}