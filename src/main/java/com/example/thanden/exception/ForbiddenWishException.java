package com.example.thanden.exception;

public class ForbiddenWishException extends RuntimeException {

    public ForbiddenWishException(String message) {
        super(message);
    }
}