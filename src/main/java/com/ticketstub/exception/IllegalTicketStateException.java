package com.ticketstub.exception;

public class IllegalTicketStateException extends RuntimeException {
    // creates an exception for actions that do not fit the ticket's current state
    public IllegalTicketStateException(String message) {
        super(message);
    }
}
