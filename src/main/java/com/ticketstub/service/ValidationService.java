package com.ticketstub.service;

import com.ticketstub.exception.InvalidTicketException;
import com.ticketstub.model.Category;
import com.ticketstub.model.Customer;
import com.ticketstub.model.Severity;

public class ValidationService {
    // validates the fields required to create a usable ticket
    public void validateTicket(String title, String description, Customer customer, Severity severity, Category category) {
        requireText(title, "Title cannot be null or blank.");
        requireText(description, "Description cannot be null or blank.");

        if (customer == null) {
            throw new InvalidTicketException("Customer cannot be null.");
        }
        if (severity == null) {
            throw new InvalidTicketException("Severity cannot be null.");
        }
        if (category == null) {
            throw new InvalidTicketException("Category cannot be null.");
        }
    }

    // reuses the same blank-check logic for title and description
    private void requireText(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new InvalidTicketException(message);
        }
    }
}
