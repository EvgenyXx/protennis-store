package com.protennis.store.common.global_exception;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.*;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;

    @BeforeEach
    void setUp() {
        handler = new GlobalExceptionHandler();
    }

    // делаем тестовую реализацию
    static class TestException extends BaseException {
        public TestException(String message, HttpStatus status, String code) {
            super(message, status, code);
        }
    }

    @Test
    void shouldHandleBaseException() {
        BaseException ex = new TestException(
                "Product not found",
                HttpStatus.NOT_FOUND,
                "PRODUCT_NOT_FOUND"
        );

        ResponseEntity<ErrorResponse> response = handler.handleBaseException(ex);

        assertEquals(404, response.getStatusCode().value());
        assertNotNull(response.getBody());
        assertEquals("Product not found", response.getBody().getMessage());
        assertEquals("PRODUCT_NOT_FOUND", response.getBody().getErrorCode());
        assertEquals(404, response.getBody().getStatus());
    }

    @Test
    void shouldHandleValidationException() {
        BindingResult bindingResult = new BeanPropertyBindingResult(new Object(), "object");

        bindingResult.addError(new FieldError("object", "name", "Name is required"));
        bindingResult.addError(new FieldError("object", "price", "Price must be > 0"));

        MethodArgumentNotValidException ex =
                new MethodArgumentNotValidException(null, bindingResult);

        ResponseEntity<ErrorResponse> response = handler.handleValidationException(ex);

        assertEquals(400, response.getStatusCode().value());
        assertNotNull(response.getBody());
        assertEquals("Validation error", response.getBody().getMessage());
        assertEquals("VALIDATION_ERROR", response.getBody().getErrorCode());

        List<String> errors = response.getBody().getErrors();
        assertEquals(2, errors.size());
        assertTrue(errors.contains("name: Name is required"));
        assertTrue(errors.contains("price: Price must be > 0"));
    }

    @Test
    void shouldHandleUnknownException() {
        Exception ex = new RuntimeException("boom");

        ResponseEntity<ErrorResponse> response = handler.handleUnknownException(ex);

        assertEquals(500, response.getStatusCode().value());
        assertNotNull(response.getBody());
        assertEquals("Internal server error", response.getBody().getMessage());
        assertEquals("INTERNAL_ERROR", response.getBody().getErrorCode());
        assertEquals(500, response.getBody().getStatus());
    }
}