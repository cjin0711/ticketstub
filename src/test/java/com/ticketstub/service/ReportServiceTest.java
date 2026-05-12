package com.ticketstub.service;

import com.ticketstub.model.Category;
import com.ticketstub.model.Customer;
import com.ticketstub.model.Severity;
import com.ticketstub.model.SupportAgent;
import com.ticketstub.model.Ticket;
import com.ticketstub.model.TicketStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReportServiceTest {
    private ReportService reportService;
    private List<Ticket> tickets;

    @BeforeEach
    // builds a mixed set of tickets for the report tests
    void setUp() {
        reportService = new ReportService();

        Customer customer = new Customer(1, "Jordan Miles", "jordan@example.com");
        SupportAgent agent = new SupportAgent(101, "Avery Chen", "Tier 1");

        Ticket newTicket = new Ticket("VPN issue", "Cannot connect to VPN", customer, Severity.LOW, Category.NETWORK);

        Ticket assignedTicket = new Ticket("Laptop issue", "Screen flickering", customer, Severity.MEDIUM, Category.HARDWARE);
        assignedTicket.setAssignedAgent(agent);
        assignedTicket.setStatus(TicketStatus.ASSIGNED);

        Ticket escalatedTicket = new Ticket("Billing issue", "Unexpected charge", customer, Severity.HIGH, Category.BILLING);
        escalatedTicket.setStatus(TicketStatus.ESCALATED);

        Ticket resolvedTicket = new Ticket("Software issue", "App crashes on launch", customer, Severity.CRITICAL, Category.SOFTWARE);
        resolvedTicket.setStatus(TicketStatus.RESOLVED);

        Ticket closedTicket = new Ticket("General request", "Need account update", customer, Severity.LOW, Category.GENERAL);
        closedTicket.setStatus(TicketStatus.CLOSED);

        tickets = List.of(newTicket, assignedTicket, escalatedTicket, resolvedTicket, closedTicket);
    }

    @Test
    // total count should match the number of tickets passed in
    void countsTotalTickets() {
        assertEquals(5, reportService.getTotalTicketCount(tickets));
    }

    @Test
    // open count should exclude closed tickets
    void countsOpenTickets() {
        assertEquals(4, reportService.getOpenTicketCount(tickets));
    }

    @Test
    // closed count should only include closed tickets
    void countsClosedTickets() {
        assertEquals(1, reportService.getClosedTicketCount(tickets));
    }

    @Test
    // status counts should include every status bucket
    void groupsByStatus() {
        Map<TicketStatus, Long> counts = reportService.getTicketCountByStatus(tickets);

        assertEquals(1L, counts.get(TicketStatus.NEW));
        assertEquals(1L, counts.get(TicketStatus.ASSIGNED));
        assertEquals(1L, counts.get(TicketStatus.ESCALATED));
        assertEquals(1L, counts.get(TicketStatus.RESOLVED));
        assertEquals(1L, counts.get(TicketStatus.CLOSED));
    }

    @Test
    // severity counts should line up with the test data
    void groupsBySeverity() {
        Map<Severity, Long> counts = reportService.getTicketCountBySeverity(tickets);

        assertEquals(2L, counts.get(Severity.LOW));
        assertEquals(1L, counts.get(Severity.MEDIUM));
        assertEquals(1L, counts.get(Severity.HIGH));
        assertEquals(1L, counts.get(Severity.CRITICAL));
    }

    @Test
    // category counts should line up with the test data
    void groupsByCategory() {
        Map<Category, Long> counts = reportService.getTicketCountByCategory(tickets);

        assertEquals(1L, counts.get(Category.NETWORK));
        assertEquals(1L, counts.get(Category.HARDWARE));
        assertEquals(1L, counts.get(Category.BILLING));
        assertEquals(1L, counts.get(Category.SOFTWARE));
        assertEquals(1L, counts.get(Category.GENERAL));
    }

    @Test
    // the summary output should include the main sections and values
    void buildsSummaryReport() {
        String report = reportService.generateSummaryReport(tickets);

        assertTrue(report.contains("Ticket Summary Report"));
        assertTrue(report.contains("Total Tickets: 5"));
        assertTrue(report.contains("Open Tickets: 4"));
        assertTrue(report.contains("Closed Tickets: 1"));
        assertTrue(report.contains("By Status:"));
        assertTrue(report.contains("- CLOSED: 1"));
        assertTrue(report.contains("By Severity:"));
        assertTrue(report.contains("- CRITICAL: 1"));
        assertTrue(report.contains("By Category:"));
        assertTrue(report.contains("- SOFTWARE: 1"));
    }

    @Test
    // empty input should still produce a valid zeroed report
    void handlesEmptyTickets() {
        String report = reportService.generateSummaryReport(List.of());
        Map<TicketStatus, Long> statusCounts = reportService.getTicketCountByStatus(List.of());

        assertEquals(0, reportService.getTotalTicketCount(List.of()));
        assertEquals(0, reportService.getOpenTicketCount(List.of()));
        assertEquals(0, reportService.getClosedTicketCount(List.of()));
        assertEquals(0L, statusCounts.get(TicketStatus.NEW));
        assertTrue(report.contains("Total Tickets: 0"));
    }
}
