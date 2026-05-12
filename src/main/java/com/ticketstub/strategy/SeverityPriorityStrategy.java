package com.ticketstub.strategy;

import com.ticketstub.model.Severity;
import com.ticketstub.model.Ticket;

public class SeverityPriorityStrategy implements PriorityStrategy {
    @Override
    // scores a ticket based on how serious the issue is
    public int calculateScore(Ticket ticket) {
        Severity severity = ticket.getSeverity();
        return switch (severity) {
            case LOW -> 1;
            case MEDIUM -> 3;
            case HIGH -> 4;
            case CRITICAL -> 5;
        };
    }
}
