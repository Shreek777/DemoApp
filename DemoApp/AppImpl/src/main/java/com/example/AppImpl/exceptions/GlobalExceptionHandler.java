package com.example.AppImpl.exceptions;

import com.example.AppImpl.dto.CustomResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    // ─────────────────────────────────────────────
    // 404 — Resource Not Found
    // ─────────────────────────────────────────────
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<CustomResponse<Object>> handleResourceNotFound(
            ResourceNotFoundException ex) {
        log.error("ResourceNotFoundException: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new CustomResponse<>(false, ex.getMessage()));
    }

    // ─────────────────────────────────────────────
    // 409 — Duplicate Resource
    // ─────────────────────────────────────────────
    @ExceptionHandler(DuplicateResourceException.class)
    public ResponseEntity<CustomResponse<Object>> handleDuplicateResource(
            DuplicateResourceException ex) {
        log.error("DuplicateResourceException: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new CustomResponse<>(false, ex.getMessage()));
    }

    // ─────────────────────────────────────────────
    // 403 — Unauthorized Action (wrong owner)
    // ─────────────────────────────────────────────
    @ExceptionHandler(UnauthorizedActionException.class)
    public ResponseEntity<CustomResponse<Object>> handleUnauthorizedAction(
            UnauthorizedActionException ex) {
        log.error("UnauthorizedActionException: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(new CustomResponse<>(false, ex.getMessage()));
    }

    // ─────────────────────────────────────────────
    // 500 — DB Save/Update/Delete failed
    // ─────────────────────────────────────────────
    @ExceptionHandler(DataPersistenceException.class)
    public ResponseEntity<CustomResponse<Object>> handleDataPersistence(
            DataPersistenceException ex) {
        log.error("DataPersistenceException: {}", ex.getMessage(), ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new CustomResponse<>(false, ex.getMessage()));
    }

    // ─────────────────────────────────────────────
    // 500 — DB Fetch/Query failed
    // ─────────────────────────────────────────────
    @ExceptionHandler(DataFetchException.class)
    public ResponseEntity<CustomResponse<Object>> handleDataFetch(
            DataFetchException ex) {
        log.error("DataFetchException: {}", ex.getMessage(), ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new CustomResponse<>(false, ex.getMessage()));
    }

    // ─────────────────────────────────────────────
    // 500 — Generic DB Exception
    // ─────────────────────────────────────────────
    @ExceptionHandler(DatabaseException.class)
    public ResponseEntity<CustomResponse<Object>> handleDatabaseException(
            DatabaseException ex) {
        log.error("DatabaseException: {}", ex.getMessage(), ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new CustomResponse<>(false, ex.getMessage()));
    }

    // ─────────────────────────────────────────────
    // 409 — SQL Constraint Violation (null, unique, FK)
    // ─────────────────────────────────────────────
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<CustomResponse<Object>> handleDataIntegrityViolation(
            DataIntegrityViolationException ex) {
        log.error("DataIntegrityViolationException: {}", ex.getMessage());

        String message;
        String rootMsg = ex.getRootCause() != null ? ex.getRootCause().getMessage() : ex.getMessage();

        if (rootMsg != null && rootMsg.contains("Duplicate entry")) {
            message = "Duplicate entry — this record already exists.";
        } else if (rootMsg != null && rootMsg.contains("cannot be null")) {
            message = "A required field is missing or null. Please check your request.";
        } else if (rootMsg != null && rootMsg.contains("foreign key constraint")) {
            message = "Related record not found. Please check the referenced ID.";
        } else {
            message = "Database constraint violation. Please check your data.";
        }

        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new CustomResponse<>(false, message));
    }

    // ─────────────────────────────────────────────
    // 500 — Raw SQL Exception
    // ─────────────────────────────────────────────
    @ExceptionHandler(SQLException.class)
    public ResponseEntity<CustomResponse<Object>> handleSQLException(SQLException ex) {
        log.error("SQLException - code: {}, state: {}, message: {}",
                ex.getErrorCode(), ex.getSQLState(), ex.getMessage());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new CustomResponse<>(false, "Database error occurred. Please try again."));
    }

    // ─────────────────────────────────────────────
    // 500 — Spring DataAccessException (JPA/Hibernate)
    // ─────────────────────────────────────────────
    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<CustomResponse<Object>> handleDataAccessException(
            DataAccessException ex) {
        log.error("DataAccessException: {}", ex.getMessage(), ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new CustomResponse<>(false, "Data access error. Please try again."));
    }

    // ─────────────────────────────────────────────
    // 400 — @Valid Validation Errors
    // ─────────────────────────────────────────────
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<CustomResponse<Map<String, String>>> handleValidation(
            MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(err -> errors.put(err.getField(), err.getDefaultMessage()));
        log.error("Validation errors: {}", errors);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new CustomResponse<>(false, "Validation failed", errors));
    }
}