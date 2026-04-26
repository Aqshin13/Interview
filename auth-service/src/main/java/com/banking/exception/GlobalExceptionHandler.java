package com.banking.exception;


import com.banking.dto.error.ApiError;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidationError(MethodArgumentNotValidException exception) {
        ApiError apiError = new ApiError();
        apiError.setMessage("Validation Error");
        apiError.setStatusCode(400);
        Map<String, String> validationError = exception.getBindingResult().getFieldErrors().stream()
                .collect(Collectors.toMap(FieldError::getField, FieldError::getDefaultMessage,
                        (x, y) -> x));
        apiError.setValidationError(validationError);
        return ResponseEntity.status(400).body(apiError);
    }

    @ExceptionHandler(CustomerNotFound.class)
    public ResponseEntity<ApiError> handleAuthException(CustomerNotFound exception) {
        ApiError apiError = new ApiError();
        apiError.setMessage(exception.getMessage());
        apiError.setStatusCode(404);
        return ResponseEntity.status(404).body(apiError);
    }

    @ExceptionHandler(AuthException.class)
    public ResponseEntity<ApiError> handleAuthException(AuthException exception) {
        ApiError apiError = new ApiError();
        apiError.setMessage(exception.getMessage());
        apiError.setStatusCode(401);
        return ResponseEntity.status(401).body(apiError);
    }


    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleCommonException(Exception exception) {
        ApiError apiError = new ApiError();
        apiError.setMessage(exception.getMessage());
        apiError.setStatusCode(500);
        return ResponseEntity.status(500).body(apiError);
    }






}
