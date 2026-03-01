package com.example.AppImpl.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
public class DataPersistenceException extends RuntimeException {
    public DataPersistenceException(String message) {
        super(message);
    }
    public DataPersistenceException(String message, Throwable cause) {
        super(message, cause);
    }
}