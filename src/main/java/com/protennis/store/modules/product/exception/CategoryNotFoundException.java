package com.protennis.store.modules.product.exception;

import com.protennis.store.common.global_exception.BaseException;
import org.springframework.http.HttpStatus;

public class CategoryNotFoundException extends BaseException {

    public CategoryNotFoundException(Long id) {
        super(
                "Категория не найдена: id=" + id,
                HttpStatus.NOT_FOUND,
                "CATEGORY_NOT_FOUND"
        );
    }
}