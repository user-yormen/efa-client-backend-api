package com.api.efa.controller;

import com.api.efa.dto.BaseResponse;
import com.api.efa.exception.NotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

// BaseNonCrudController.java
@Slf4j
//@RestControllerAdvice
public abstract class BaseNonCrudController {

    protected <T> ResponseEntity<BaseResponse<T>> success(T data) {
        return success("Operation completed successfully", data);
    }

    protected <T> ResponseEntity<BaseResponse<T>> success(String message, T data) {
        return ResponseEntity.ok(BaseResponse.success(message, data));
    }

    protected <T> ResponseEntity<BaseResponse<T>> created(String message, T data) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(BaseResponse.success(message, data));
    }

    // Keep all the existing error handling methods from BaseController
    @ExceptionHandler(NotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public BaseResponse<Void> handleNotFoundException(NotFoundException ex) {
        log.error("Resource not found: {}", ex.getMessage());
        return BaseResponse.error(ex.getMessage());
    }

}