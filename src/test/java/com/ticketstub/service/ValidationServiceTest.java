package com.ticketstub.service;

import com.ticketstub.exception.InvalidTicketException;
import com.ticketstub.model.Category;
import com.ticketstub.model.Customer;
import com.ticketstub.model.Severity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ValidationServiceTest {
    private ValidationService validationService;
    private Customer customer;

    @BeforeEach
    // creates a clean validator and a shared customer for the tests
    void setUp() {
        validationService = new ValidationService();
        customer = new Customer(1, "Jordan Miles", "jordan@example.com");
    }

    @Test
    // valid ticket input should pass without throwing
    void acceptsValidInput() {
        assertDoesNotThrow(() -> validationService.validateTicket(
            "Cannot access VPN",
            "Customer cannot authenticate after password reset.",
            customer,
            Severity.HIGH,
            Category.NETWORK
        ));
    }

    @Test
    // a missing title should fail validation
    void rejectsNullTitle() {
        assertInvalid(null, "Description", customer, Severity.LOW, Category.GENERAL, "Title cannot be null or blank.");
    }

    @Test
    // a blank title should fail validation
    void rejectsBlankTitle() {
        assertInvalid("   ", "Description", customer, Severity.LOW, Category.GENERAL, "Title cannot be null or blank.");
    }

    @Test
    // a missing description should fail validation
    void rejectsNullDescription() {
        assertInvalid("Title", null, customer, Severity.LOW, Category.GENERAL, "Description cannot be null or blank.");
    }

    @Test
    // a blank description should fail validation
    void rejectsBlankDescription() {
        assertInvalid("Title", "   ", customer, Severity.LOW, Category.GENERAL, "Description cannot be null or blank.");
    }

    @Test
    // a missing customer should fail validation
    void rejectsNullCustomer() {
        assertInvalid("Title", "Description", null, Severity.LOW, Category.GENERAL, "Customer cannot be null.");
    }

    @Test
    // a missing severity should fail validation
    void rejectsNullSeverity() {
        assertInvalid("Title", "Description", customer, null, Category.GENERAL, "Severity cannot be null.");
    }

    @Test
    // a missing category should fail validation
    void rejectsNullCategory() {
        assertInvalid("Title", "Description", customer, Severity.LOW, null, "Category cannot be null.");
    }

    // reuses the same assertion pattern for invalid input cases
    private void assertInvalid(
        String title,
        String description,
        Customer customer,
        Severity severity,
        Category category,
        String expectedMessage
    ) {
        InvalidTicketException exception = assertThrows(
            InvalidTicketException.class,
            () -> validationService.validateTicket(title, description, customer, severity, category)
        );

        assertEquals(expectedMessage, exception.getMessage());
    }
}
