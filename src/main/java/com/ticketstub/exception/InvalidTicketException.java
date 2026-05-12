package com.ticketstub.exception;

public class InvalidTicketException extends RuntimeException {
    // creates an exception for bad ticket input or invalid actions
    public InvalidTicketException(String message) {
        super(message);
    }
}
