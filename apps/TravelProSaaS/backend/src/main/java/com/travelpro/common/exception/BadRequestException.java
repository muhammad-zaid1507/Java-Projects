package com.travelpro.common.exception;

/** 400 — the client sent invalid data or violated a business rule. */
public class BadRequestException extends RuntimeException {
    public BadRequestException(String message) {
        super(message);
    }
}
