package com.travelpro.common.exception;

/** 404 — the requested record does not exist (or not within the caller's tenant). */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
