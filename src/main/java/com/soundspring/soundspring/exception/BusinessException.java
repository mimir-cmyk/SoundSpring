package com.soundspring.soundspring.exception;

import org.springframework.http.HttpStatus;

/** A trusted message key, never user input or an exception detail. */
public class BusinessException extends RuntimeException {
    private final HttpStatus status;
    private final String key;

    public BusinessException(HttpStatus status, String key) { this(status, key, null); }
    public BusinessException(HttpStatus status, String key, Throwable cause) {
        super(key, cause);
        this.status = status;
        this.key = key;
    }
    public HttpStatus getStatus() { return status; }
    public String getKey() { return key; }
}
