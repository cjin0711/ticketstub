package com.ticketstub.service;

import com.ticketstub.model.Ticket;
import com.ticketstub.model.TicketStatus;
import com.ticketstub.repository.TicketRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DataSeederTest {
    private TicketManager ticketManager;
    private DataSeeder dataSeeder;

    @BeforeEach
    // creates a fresh manager and seeder for each test
    void setUp() {
        ticketManager = new TicketManager(new TicketRepository(), new ValidationService());
        dataSeeder = new DataSeeder();
    }

    @Test
    // seeding an empty repository should add the starter tickets
    void seedsEmptyRepository() {
        List<Ticket> seededTickets = dataSeeder.seedSampleData(ticketManager);

        assertEquals(3, seededTickets.size());
        assertEquals(3, ticketManager.getAllTickets().size());
        assertTrue(seededTickets.stream().anyMatch(ticket -> ticket.getStatus() == TicketStatus.ASSIGNED));
        assertTrue(seededTickets.stream().anyMatch(ticket -> ticket.getStatus() == TicketStatus.RESOLVED));
        assertTrue(seededTickets.stream().anyMatch(ticket -> ticket.getStatus() == TicketStatus.ESCALATED));
    }

    @Test
    // running the seeder twice should not add duplicates
    void avoidsDuplicateSeedData() {
        List<Ticket> firstRun = dataSeeder.seedSampleData(ticketManager);
        List<Ticket> secondRun = dataSeeder.seedSampleData(ticketManager);

        assertEquals(3, firstRun.size());
        assertEquals(3, secondRun.size());
        assertEquals(3, ticketManager.getAllTickets().size());
        assertFalse(ticketManager.getAllTickets().isEmpty());
    }
}
