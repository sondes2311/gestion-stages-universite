package com.universite.stages.exception;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestControllerAdvice(
    basePackages = "com.universite.stages.presentation.rest"
)
@Order(Ordered.HIGHEST_PRECEDENCE)
public class RestExceptionHandler {

    // 1. Resource not found — 404
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleNotFound(
            ResourceNotFoundException ex) {

        return buildResponse(
                HttpStatus.NOT_FOUND,
                ex.getMessage()
        );
    }


    // 2. Business error — 400
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<Map<String, Object>> handleBusiness(
            BusinessException ex) {

        return buildResponse(
                HttpStatus.BAD_REQUEST,
                ex.getMessage()
        );
    }


    // 3. Invalid argument — 400
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> handleBadRequest(
            IllegalArgumentException ex) {

        return buildResponse(
                HttpStatus.BAD_REQUEST,
                ex.getMessage()
        );
    }


    // 4. Access denied — 403
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Map<String, Object>> handleAccessDenied(
            AccessDeniedException ex) {

        return buildResponse(
                HttpStatus.FORBIDDEN,
                "You do not have the required permissions "
                + "to access this resource."
        );
    }


    // 5. State conflict — 409
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Map<String, Object>> handleConflict(
            IllegalStateException ex) {

        return buildResponse(
                HttpStatus.CONFLICT,
                ex.getMessage()
        );
    }


    // 6. Database integrity conflict — 409
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, Object>> handleDataIntegrity(
            DataIntegrityViolationException ex) {

        return buildResponse(
                HttpStatus.CONFLICT,
                "The operation violates a data integrity constraint."
        );
    }


    // 7. DTO validation errors — 400
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidation(
            MethodArgumentNotValidException ex) {

        Map<String, String> errors = new LinkedHashMap<>();

        ex.getBindingResult()
                .getFieldErrors()
                .forEach(error ->
                    errors.putIfAbsent(
                        error.getField(),
                        error.getDefaultMessage()
                    )
                );

        ex.getBindingResult()
                .getGlobalErrors()
                .forEach(error ->
                    errors.putIfAbsent(
                        error.getObjectName(),
                        error.getDefaultMessage()
                    )
                );

        Map<String, Object> response = new LinkedHashMap<>();

        response.put("status", 400);
        response.put("message", "Validation error");
        response.put("errors", errors);

        return ResponseEntity
                .badRequest()
                .body(response);
    }


    // 8. Invalid JSON — 400
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> handleInvalidJson(
            HttpMessageNotReadableException ex) {

        return buildResponse(
                HttpStatus.BAD_REQUEST,
                "The JSON body is invalid or malformed."
        );
    }


    // 9. Incorrect parameter type — 400
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Map<String, Object>> handleTypeMismatch(
            MethodArgumentTypeMismatchException ex) {

        return buildResponse(
                HttpStatus.BAD_REQUEST,
                "The parameter '" + ex.getName()
                + "' has an incorrect format."
        );
    }


    // 10. Explicit HTTP exceptions
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, Object>> handleResponseStatus(
            ResponseStatusException ex) {

        Map<String, Object> response = new LinkedHashMap<>();

        response.put("status", ex.getStatusCode().value());

        response.put(
                "message",
                ex.getStatusCode().is5xxServerError()
                    ? "An internal error occurred."
                    : ex.getReason() != null
                        ? ex.getReason()
                        : "The request could not be processed."
        );

        return ResponseEntity
                .status(ex.getStatusCode())
                .headers(ex.getHeaders())
                .body(response);
    }


    // 11. Unexpected exceptions
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleUnexpected(
            Exception ex) {

        // Preserve HTTP exception statuses from Spring
        if (ex instanceof ErrorResponse errorResponse) {

            Map<String, Object> response = new LinkedHashMap<>();

            response.put(
                    "status",
                    errorResponse.getStatusCode().value()
            );

            if (errorResponse.getStatusCode().is5xxServerError()) {

                log.error("Internal HTTP error", ex);

                response.put(
                        "message",
                        "An internal error occurred."
                );

            } else {

                response.put(
                        "message",
                        "The request could not be processed."
                );
            }

            return ResponseEntity
                    .status(errorResponse.getStatusCode())
                    .headers(errorResponse.getHeaders())
                    .body(response);
        }

        log.error("Unexpected REST error", ex);

        return buildResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "An internal error occurred."
        );
    }


    // Common helper to build JSON responses
    private ResponseEntity<Map<String, Object>> buildResponse(
            HttpStatus status,
            String message) {

        Map<String, Object> response = new LinkedHashMap<>();

        response.put("status", status.value());
        response.put("message", message);

        return ResponseEntity
                .status(status)
                .body(response);
    }
}
