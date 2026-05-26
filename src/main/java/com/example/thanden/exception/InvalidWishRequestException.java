package com.example.thanden.exception;

public class InvalidWishRequestException extends RuntimeException {

    public InvalidWishRequestException(String message) {
        super(message);
    }
}