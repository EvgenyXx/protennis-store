package com.protennis.store.modules.product.exception;

import com.protennis.store.common.global_exception.BaseException;
import org.springframework.http.HttpStatus;

public class CategoryAlreadyException extends BaseException {


    public CategoryAlreadyException(String name){
        super(
                "Такая категория уже существует: " + name,
                HttpStatus.CONFLICT,
                "CATEGORY_ALREADY"
        );
    }
}
