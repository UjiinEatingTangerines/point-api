package com.musinsa.point.exception;

import org.springframework.http.HttpStatus;

public enum ErrorCode {
    ACCRUE_AMOUNT_INVALID(HttpStatus.BAD_REQUEST),
    EXPIRY_DAYS_INVALID(HttpStatus.BAD_REQUEST),
    HOLDING_LIMIT_EXCEEDED(HttpStatus.CONFLICT),
    POINT_KEY_NOT_FOUND(HttpStatus.NOT_FOUND),
    ACCRUE_CANCEL_NOT_ALLOWED(HttpStatus.CONFLICT),
    INSUFFICIENT_POINT_BALANCE(HttpStatus.CONFLICT),
    USE_CANCEL_AMOUNT_EXCEEDS(HttpStatus.CONFLICT),
    INVALID_REQUEST(HttpStatus.BAD_REQUEST);

    private final HttpStatus httpStatus;

    ErrorCode(HttpStatus httpStatus) {
        this.httpStatus = httpStatus;
    }

    public HttpStatus getHttpStatus() {
        return httpStatus;
    }
}
