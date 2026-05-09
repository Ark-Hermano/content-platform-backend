package com.content.platform.exceptions;

import com.content.platform.dtos.InternalServerError;
import com.content.platform.dtos.NotFoundErrorResponse;
import com.content.platform.dtos.ValidationErrorResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ValidationErrorResponse> handleValidation(MethodArgumentNotValidException ex) {

        Map<String, String> errors = new HashMap<>();

        ex.getBindingResult().getFieldErrors().forEach(error ->
                errors.put(error.getField(), error.getDefaultMessage())
        );

        ValidationErrorResponse response = new ValidationErrorResponse(
                LocalDateTime.now(),
                400,
                "Validation error",
                errors
        );

        return ResponseEntity.badRequest().body(response);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public NotFoundErrorResponse handleNotFound(NoResourceFoundException ex) {
        return new NotFoundErrorResponse(
                LocalDateTime.now(),
                404,
                "Endpoint not found",
                ex.getMessage()
        );
    }

    @ExceptionHandler(org.springframework.dao.DataAccessException.class)
    public ResponseEntity<InternalServerError> handleInternalServer(Exception ex) {

        InternalServerError response = new InternalServerError(
                LocalDateTime.now(),
                500,
                "Internal Server Error",
                "An unexpected error occurred on the server"
        );

        return ResponseEntity.status(500).body(response);
    }

}
