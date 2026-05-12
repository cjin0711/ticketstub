package com.ticketstub.strategy;

import com.ticketstub.model.Ticket;

import java.time.Duration;
import java.time.LocalDateTime;

public class TimePriorityStrategy implements PriorityStrategy {
    @Override
    // adds a little more urgency as a ticket sits around longer
    public int calculateScore(Ticket ticket) {
        long hoursOpen = Duration.between(ticket.getCreatedAt(), LocalDateTime.now()).toHours();

        // Older tickets get a small score bump so they do not sit untouched forever.
        if (hoursOpen >= 72) {
            return 3;
        }
        if (hoursOpen >= 24) {
            return 2;
        }
        if (hoursOpen >= 8) {
            return 1;
        }
        return 0;
    }
}
