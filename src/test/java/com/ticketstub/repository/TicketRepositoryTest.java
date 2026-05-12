package com.ticketstub.repository;

import com.ticketstub.exception.TicketNotFoundException;
import com.ticketstub.model.Category;
import com.ticketstub.model.Customer;
import com.ticketstub.model.Severity;
import com.ticketstub.model.Ticket;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TicketRepositoryTest {
    private TicketRepository ticketRepository;

    @BeforeEach
    // creates a fresh repository for each test
    void setUp() {
        ticketRepository = new TicketRepository();
    }

    @Test
    // saving a ticket should assign an id and make it retrievable
    void saveAssignsIdAndFindByIdReturnsTicket() {
        Ticket ticket = buildTicket("VPN issue");

        Ticket savedTicket = ticketRepository.save(ticket);

        assertTrue(savedTicket.getId() > 0);
        assertEquals(savedTicket, ticketRepository.findById(savedTicket.getId()));
    }

    @Test
    // new tickets should get ids in sequence
    void saveAssignsIncrementingIds() {
        Ticket firstTicket = ticketRepository.save(buildTicket("First"));
        Ticket secondTicket = ticketRepository.save(buildTicket("Second"));

        assertEquals(firstTicket.getId() + 1, secondTicket.getId());
    }

    @Test
    // the repository should return every saved ticket
    void findAllReturnsSavedTickets() {
        Ticket firstTicket = ticketRepository.save(buildTicket("Email issue"));
        Ticket secondTicket = ticketRepository.save(buildTicket("Hardware issue"));

        List<Ticket> tickets = ticketRepository.findAll();

        assertEquals(2, tickets.size());
        assertTrue(tickets.contains(firstTicket));
        assertTrue(tickets.contains(secondTicket));
    }

    @Test
    // deleting a ticket should remove it from later lookups
    void deleteByIdRemovesTicket() {
        Ticket savedTicket = ticketRepository.save(buildTicket("Delete me"));

        ticketRepository.deleteById(savedTicket.getId());

        assertFalse(ticketRepository.exists(savedTicket.getId()));
        assertThrows(TicketNotFoundException.class, () -> ticketRepository.findById(savedTicket.getId()));
    }

    @Test
    // missing ids should throw instead of returning null
    void findByIdThrowsWhenTicketDoesNotExist() {
        TicketNotFoundException exception = assertThrows(
            TicketNotFoundException.class,
            () -> ticketRepository.findById(999)
        );

        assertEquals("Ticket with id 999 was not found.", exception.getMessage());
    }

    @Test
    // deleting a missing id should also throw
    void deleteByIdThrowsWhenTicketDoesNotExist() {
        TicketNotFoundException exception = assertThrows(
            TicketNotFoundException.class,
            () -> ticketRepository.deleteById(404)
        );

        assertEquals("Ticket with id 404 was not found.", exception.getMessage());
    }

    @Test
    // exists should reflect whether a saved id is present
    void existsReflectsRepositoryState() {
        Ticket savedTicket = ticketRepository.save(buildTicket("Printer issue"));

        assertTrue(ticketRepository.exists(savedTicket.getId()));
        assertFalse(ticketRepository.exists(savedTicket.getId() + 1));
    }

    // builds a basic ticket used by the repository tests
    private Ticket buildTicket(String title) {
        Customer customer = new Customer(1, "Jordan Miles", "jordan@example.com");
        Ticket ticket = new Ticket(
            title,
            "Detailed description for " + title,
            customer,
            Severity.MEDIUM,
            Category.NETWORK
        );

        assertNotNull(ticket);
        return ticket;
    }
}
