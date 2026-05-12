package com.ticketstub.service;

import com.ticketstub.model.Category;
import com.ticketstub.model.Customer;
import com.ticketstub.model.Priority;
import com.ticketstub.model.Severity;
import com.ticketstub.model.Ticket;
import com.ticketstub.strategy.PriorityStrategy;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PriorityCalculatorTest {
    @Test
    // multiple strategy scores should combine into one priority
    void combinesStrategyScores() {
        PriorityCalculator calculator = new PriorityCalculator(List.of(
            fixedScoreStrategy(2),
            fixedScoreStrategy(3)
        ));

        Priority priority = calculator.calculatePriority(buildTicket(Severity.LOW, LocalDateTime.now()));

        assertEquals(Priority.HIGH, priority);
    }

    @Test
    // a recent low-severity ticket should stay low priority
    void keepsRecentLowSeverityLow() {
        PriorityCalculator calculator = new PriorityCalculator();

        Priority priority = calculator.calculatePriority(buildTicket(Severity.LOW, LocalDateTime.now().minusHours(1)));

        assertEquals(Priority.LOW, priority);
    }

    @Test
    // an older high-severity ticket should end up high priority
    void raisesOlderHighSeverity() {
        PriorityCalculator calculator = new PriorityCalculator();

        Priority priority = calculator.calculatePriority(buildTicket(Severity.HIGH, LocalDateTime.now().minusHours(30)));

        assertEquals(Priority.HIGH, priority);
    }

    @Test
    // a very old critical ticket should reach critical priority
    void reachesCriticalForStaleTicket() {
        PriorityCalculator calculator = new PriorityCalculator();

        Priority priority = calculator.calculatePriority(buildTicket(Severity.CRITICAL, LocalDateTime.now().minusHours(80)));

        assertEquals(Priority.CRITICAL, priority);
    }

    // builds a ticket with a custom timestamp for time-based scoring
    private Ticket buildTicket(Severity severity, LocalDateTime createdAt) {
        Customer customer = new Customer(1, "Jordan Miles", "jordan@example.com");
        return new Ticket(
            0,
            "Priority test",
            "Priority test description",
            customer,
            severity,
            Category.NETWORK,
            createdAt
        );
    }

    // creates a simple strategy stub that always returns the same score
    private PriorityStrategy fixedScoreStrategy(int score) {
        return ticket -> score;
    }
}
