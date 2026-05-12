package com.ticketstub.service;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.ticketstub.model.Category;
import com.ticketstub.model.Customer;
import com.ticketstub.model.Severity;
import com.ticketstub.model.Ticket;

class DuplicateDetectorTest {
    private DuplicateDetector duplicateDetector;
    private Customer customer;

    @BeforeEach
    // creates a fresh detector and shared customer for the tests
    void setUp() {
        duplicateDetector = new DuplicateDetector();
        customer = new Customer(1, "Jordan Miles", "jordan@example.com");
    }

    @Test
    // matching title and description should count as a duplicate
    void matchesSameTitleAndDescription() {
        Ticket candidate = buildTicket("VPN issue", "Customer cannot connect to VPN.");
        Ticket existing = buildTicket("VPN issue", "Customer cannot connect to VPN.");

        assertTrue(duplicateDetector.isDuplicate(candidate, List.of(existing)));
    }

    @Test
    // small casing and spacing differences should still match
    void ignoresCaseAndWhitespace() {
        Ticket candidate = buildTicket("VPN issue", "Customer cannot connect to VPN.");
        Ticket existing = buildTicket("VPN issue", "Customer cannot connect to VPN.");

        assertTrue(duplicateDetector.isDuplicate(candidate, List.of(existing)));
    }

    @Test
    // matching just the title should not count as a duplicate
    void ignoresTitleOnlyMatch() {
        Ticket candidate = buildTicket("VPN issue", "Customer cannot connect to VPN.");
        Ticket existing = buildTicket("VPN issue", "Printer does not respond.");

        assertFalse(duplicateDetector.isDuplicate(candidate, List.of(existing)));
    }

    @Test
    // the duplicate list should only include matching tickets
    void returnsMatchingDuplicates() {
        Ticket candidate = buildTicket("VPN issue", "Customer cannot connect to VPN.");
        Ticket matchingOne = buildTicket("VPN issue", "Customer cannot connect to VPN.");
        Ticket matchingTwo = buildTicket(" VPN issue ", "Customer cannot connect to VPN.");
        Ticket nonMatching = buildTicket("Billing issue", "Unexpected charge on account.");

        List<Ticket> duplicates = duplicateDetector.findDuplicates(
            candidate,
            List.of(matchingOne, matchingTwo, nonMatching)
        );

        assertEquals(2, duplicates.size());
        assertTrue(duplicates.contains(matchingOne));
        assertTrue(duplicates.contains(matchingTwo));
    }

    // builds a ticket used by the duplicate detector tests
    private Ticket buildTicket(String title, String description) {
        return new Ticket(title, description, customer, Severity.MEDIUM, Category.NETWORK);
    }
}
