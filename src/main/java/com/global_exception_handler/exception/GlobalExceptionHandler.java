package com.global_exception_handler.exception;

import com.global_exception_handler.dto.ApiResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.NoHandlerFoundException;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@ControllerAdvice
public class GlobalExceptionHandler {

    // 1. Business Logic / General Exceptions (400)
    @ExceptionHandler(GeneralException.class)
    public ResponseEntity<ApiResponse<Object>> handleGeneralException(GeneralException ex, WebRequest request) {
        return new ResponseEntity<>(ApiResponse.failed(ex.getMessage(), null), HttpStatus.BAD_REQUEST);
    }

    // 2. Not Found Exceptions (404)
    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ApiResponse<Object>> handleNotFoundException(NotFoundException ex, WebRequest request) {
        return new ResponseEntity<>(ApiResponse.failed(ex.getMessage(), null), HttpStatus.NOT_FOUND);
    }

    // 3. Validation Exceptions (400)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Object>> handleValidationExceptions(MethodArgumentNotValidException ex, WebRequest request) {
        Map<String, String> errors = new HashMap<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            errors.put(error.getField(), error.getDefaultMessage());
        }
        return new ResponseEntity<>(ApiResponse.failed("Validation Error", errors), HttpStatus.BAD_REQUEST);
    }

    // 4. Method Not Supported (405)
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ApiResponse<Object>> handleMethodNotSupported(HttpRequestMethodNotSupportedException ex, WebRequest request) {
        return new ResponseEntity<>(ApiResponse.failed("Method not supported: " + ex.getMethod(), null), HttpStatus.METHOD_NOT_ALLOWED);
    }

    // 5. URL Not Found (404) - Requires spring.mvc.throw-exception-if-no-handler-found=true
    @ExceptionHandler(NoHandlerFoundException.class)
    public ResponseEntity<ApiResponse<Object>> handleNoHandlerFoundException(NoHandlerFoundException ex, WebRequest request) {
        return new ResponseEntity<>(ApiResponse.failed("Endpoint not found: " + ex.getRequestURL(), null), HttpStatus.NOT_FOUND);
    }

    // 6. Database Constraint Violations (409)
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiResponse<Object>> handleDataIntegrityViolationException(DataIntegrityViolationException ex, WebRequest request) {
        log.error("Data Integrity Violation", ex);
        // Secure: Do not leak DB details, just return a generic conflict message
        return new ResponseEntity<>(ApiResponse.failed(com.global_exception_handler.constant.AppConstants.ERROR_SAVE_DB, null), HttpStatus.CONFLICT);
    }

    // 7. General Database Errors (500)
    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<ApiResponse<Object>> handleDataAccessException(DataAccessException ex, WebRequest request) {
        log.error("Database Error", ex);
        // Secure: Hide actual SQL exceptions from user
        return new ResponseEntity<>(ApiResponse.failed(com.global_exception_handler.constant.AppConstants.ERROR_SAVE_DB, null), HttpStatus.INTERNAL_SERVER_ERROR);
    }

    // 8. Unexpected/Fallback Exceptions (500)
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Object>> handleAllExceptions(Exception ex, WebRequest request) {
        log.error("Unexpected Internal Server Error", ex);
        // Secure: Hide code details from the user
        return new ResponseEntity<>(ApiResponse.failed(com.global_exception_handler.constant.AppConstants.UNEXPECTED_ERROR, null), HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
