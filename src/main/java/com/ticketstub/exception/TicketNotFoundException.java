package com.ticketstub.exception;

public class TicketNotFoundException extends RuntimeException {
    // creates an exception for missing tickets
    public TicketNotFoundException(String message) {
        super(message);
    }
}
