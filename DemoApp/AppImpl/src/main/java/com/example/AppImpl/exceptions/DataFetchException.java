package com.example.AppImpl.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
public class DataFetchException extends RuntimeException {
    public DataFetchException(String message) {
        super(message);
    }
    public DataFetchException(String message, Throwable cause) {
        super(message, cause);
    }
}