package com.ticketstub.service;

import com.ticketstub.model.Priority;
import com.ticketstub.model.Ticket;
import com.ticketstub.strategy.PriorityStrategy;
import com.ticketstub.strategy.SeverityPriorityStrategy;
import com.ticketstub.strategy.TimePriorityStrategy;

import java.util.ArrayList;
import java.util.List;

public class PriorityCalculator {
    private final List<PriorityStrategy> strategies;

    // uses the built-in severity and age rules
    public PriorityCalculator() {
        this(List.of(
            new SeverityPriorityStrategy(),
            new TimePriorityStrategy()
        ));
    }

    // stores the strategies that should contribute to the final score
    public PriorityCalculator(List<PriorityStrategy> strategies) {
        this.strategies = new ArrayList<>(strategies);
    }

    // combines all strategy scores into one priority level
    public Priority calculatePriority(Ticket ticket) {
        int totalScore = 0;

        for (PriorityStrategy strategy : strategies) {
            totalScore += strategy.calculateScore(ticket);
        }

        return Priority.fromScore(totalScore);
    }
}
