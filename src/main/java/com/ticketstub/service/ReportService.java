package com.ticketstub.service;

import com.ticketstub.model.Category;
import com.ticketstub.model.Severity;
import com.ticketstub.model.Ticket;
import com.ticketstub.model.TicketStatus;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class ReportService {
    // returns the total number of tickets in the report
    public int getTotalTicketCount(List<Ticket> tickets) {
        return tickets.size();
    }

    // counts tickets that are still open in some form
    public long getOpenTicketCount(List<Ticket> tickets) {
        long openCount = 0;

        for (Ticket ticket : tickets) {
            if (ticket.getStatus() != TicketStatus.CLOSED) {
                openCount++;
            }
        }

        return openCount;
    }

    // counts tickets that have been fully closed
    public long getClosedTicketCount(List<Ticket> tickets) {
        long closedCount = 0;

        for (Ticket ticket : tickets) {
            if (ticket.getStatus() == TicketStatus.CLOSED) {
                closedCount++;
            }
        }

        return closedCount;
    }

    // groups ticket counts by status
    public Map<TicketStatus, Long> getTicketCountByStatus(List<Ticket> tickets) {
        Map<TicketStatus, Long> statusCounts = initializeCounts(TicketStatus.values());
        for (Ticket ticket : tickets) {
            statusCounts.put(ticket.getStatus(), statusCounts.get(ticket.getStatus()) + 1);
        }
        return statusCounts;
    }

    // groups ticket counts by severity
    public Map<Severity, Long> getTicketCountBySeverity(List<Ticket> tickets) {
        Map<Severity, Long> severityCounts = initializeCounts(Severity.values());
        for (Ticket ticket : tickets) {
            severityCounts.put(ticket.getSeverity(), severityCounts.get(ticket.getSeverity()) + 1);
        }
        return severityCounts;
    }

    // groups ticket counts by category
    public Map<Category, Long> getTicketCountByCategory(List<Ticket> tickets) {
        Map<Category, Long> categoryCounts = initializeCounts(Category.values());
        for (Ticket ticket : tickets) {
            categoryCounts.put(ticket.getCategory(), categoryCounts.get(ticket.getCategory()) + 1);
        }
        return categoryCounts;
    }

    // builds a plain text summary that the CLI can print directly
    public String generateSummaryReport(List<Ticket> tickets) {
        StringBuilder report = new StringBuilder();

        report.append("Ticket Summary Report").append(System.lineSeparator());
        report.append("Total Tickets: ").append(getTotalTicketCount(tickets)).append(System.lineSeparator());
        report.append("Open Tickets: ").append(getOpenTicketCount(tickets)).append(System.lineSeparator());
        report.append("Closed Tickets: ").append(getClosedTicketCount(tickets)).append(System.lineSeparator());

        appendSection(report, "By Status", getTicketCountByStatus(tickets));
        appendSection(report, "By Severity", getTicketCountBySeverity(tickets));
        appendSection(report, "By Category", getTicketCountByCategory(tickets));

        return report.toString();
    }

    // fills a map with zero values so every enum entry appears in the report
    private <E extends Enum<E>> Map<E, Long> initializeCounts(E[] values) {
        Map<E, Long> counts = new EnumMap<>(values[0].getDeclaringClass());
        for (E value : values) {
            counts.put(value, 0L);
        }
        return counts;
    }

    // adds one titled count section to the final report text
    private <E extends Enum<E>> void appendSection(StringBuilder report, String title, Map<E, Long> counts) {
        report.append(title).append(':').append(System.lineSeparator());
        for (Map.Entry<E, Long> entry : counts.entrySet()) {
            report.append("- ")
                .append(entry.getKey().name())
                .append(": ")
                .append(entry.getValue())
                .append(System.lineSeparator());
        }
    }
}
