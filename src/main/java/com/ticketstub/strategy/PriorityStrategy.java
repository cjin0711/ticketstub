package com.ticketstub.strategy;

import com.ticketstub.model.Ticket;

public interface PriorityStrategy {
    // returns the score this strategy adds for a given ticket
    int calculateScore(Ticket ticket);
}
