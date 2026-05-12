package com.ticketstub.service;

import com.ticketstub.exception.IllegalTicketStateException;
import com.ticketstub.exception.InvalidTicketException;
import com.ticketstub.exception.TicketNotFoundException;
import com.ticketstub.model.Category;
import com.ticketstub.model.Customer;
import com.ticketstub.model.Priority;
import com.ticketstub.model.Severity;
import com.ticketstub.model.SupportAgent;
import com.ticketstub.model.Ticket;
import com.ticketstub.model.TicketStatus;
import com.ticketstub.repository.TicketRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TicketManagerTest {
    private TicketManager ticketManager;
    private Customer customer;
    private SupportAgent supportAgent;

    @BeforeEach
    // creates a fresh manager and shared test users
    void setUp() {
        ticketManager = new TicketManager(new TicketRepository(), new ValidationService());
        customer = new Customer(1, "Jordan Miles", "jordan@example.com");
        supportAgent = new SupportAgent(101, "Avery Chen", "Tier 1");
    }

    @Test
    // creating a ticket should save it with default state and priority
    void createsTicket() {
        Ticket ticket = ticketManager.createTicket(
            "VPN issue",
            "Customer cannot connect to VPN.",
            customer,
            Severity.MEDIUM,
            Category.NETWORK
        );

        assertTrue(ticket.getId() > 0);
        assertEquals(Priority.MEDIUM, ticket.getPriority());
        assertEquals(TicketStatus.NEW, ticket.getStatus());
        assertEquals(ticket, ticketManager.getTicketById(ticket.getId()));
    }

    @Test
    // tickets with the same title and description should be blocked as duplicates
    void rejectsDuplicateTicket() {
        ticketManager.createTicket(
            "VPN issue",
            "Customer cannot connect to VPN.",
            customer,
            Severity.MEDIUM,
            Category.NETWORK
        );

        InvalidTicketException exception = assertThrows(
            InvalidTicketException.class,
            () -> ticketManager.createTicket(
                "  vpn issue  ",
                "customer cannot connect to vpn.",
                customer,
                Severity.MEDIUM,
                Category.NETWORK
            )
        );

        assertEquals("Duplicate ticket detected. A matching title and description already exist.", exception.getMessage());
    }

    @Test
    // assigning a ticket should store the agent and update the status
    void assignsTicket() {
        Ticket ticket = createTicket();

        Ticket updatedTicket = ticketManager.assignTicket(ticket.getId(), supportAgent);

        assertEquals(TicketStatus.ASSIGNED, updatedTicket.getStatus());
        assertEquals(supportAgent, updatedTicket.getAssignedAgent());
    }

    @Test
    // null agents should be rejected
    void rejectsNullAgent() {
        Ticket ticket = createTicket();

        InvalidTicketException exception = assertThrows(
            InvalidTicketException.class,
            () -> ticketManager.assignTicket(ticket.getId(), null)
        );

        assertEquals("Assigned agent cannot be null.", exception.getMessage());
    }

    @Test
    // escalation should increase severity and refresh priority
    void escalatesTicket() {
        Ticket ticket = createTicket();

        Ticket updatedTicket = ticketManager.escalateTicket(ticket.getId());

        assertEquals(Severity.HIGH, updatedTicket.getSeverity());
        assertEquals(Priority.HIGH, updatedTicket.getPriority());
        assertEquals(TicketStatus.ESCALATED, updatedTicket.getStatus());
    }

    @Test
    // resolving a ticket should update only the status
    void resolvesTicket() {
        Ticket ticket = createTicket();

        Ticket updatedTicket = ticketManager.resolveTicket(ticket.getId());

        assertEquals(TicketStatus.RESOLVED, updatedTicket.getStatus());
    }

    @Test
    // closing a ticket should move it to the closed state
    void closesTicket() {
        Ticket ticket = createTicket();

        Ticket updatedTicket = ticketManager.closeTicket(ticket.getId());

        assertEquals(TicketStatus.CLOSED, updatedTicket.getStatus());
    }

    @Test
    // closed tickets should not be resolved again
    void blocksResolveAfterClose() {
        Ticket ticket = createTicket();
        ticketManager.closeTicket(ticket.getId());

        IllegalTicketStateException exception = assertThrows(
            IllegalTicketStateException.class,
            () -> ticketManager.resolveTicket(ticket.getId())
        );

        assertEquals("Ticket " + ticket.getId() + " is already closed.", exception.getMessage());
    }

    @Test
    // closed tickets should not be closed a second time
    void blocksSecondClose() {
        Ticket ticket = createTicket();
        ticketManager.closeTicket(ticket.getId());

        IllegalTicketStateException exception = assertThrows(
            IllegalTicketStateException.class,
            () -> ticketManager.closeTicket(ticket.getId())
        );

        assertEquals("Ticket " + ticket.getId() + " is already closed.", exception.getMessage());
    }

    @Test
    // manager operations should throw when the ticket id does not exist
    void throwsForMissingTicket() {
        assertThrows(TicketNotFoundException.class, () -> ticketManager.getTicketById(999));
        assertThrows(TicketNotFoundException.class, () -> ticketManager.assignTicket(999, supportAgent));
        assertThrows(TicketNotFoundException.class, () -> ticketManager.escalateTicket(999));
        assertThrows(TicketNotFoundException.class, () -> ticketManager.resolveTicket(999));
        assertThrows(TicketNotFoundException.class, () -> ticketManager.closeTicket(999));
        assertThrows(TicketNotFoundException.class, () -> ticketManager.deleteTicket(999));
    }

    @Test
    // deleting through the manager should remove the stored ticket
    void deletesTicket() {
        Ticket ticket = createTicket();

        ticketManager.deleteTicket(ticket.getId());

        assertThrows(TicketNotFoundException.class, () -> ticketManager.getTicketById(ticket.getId()));
    }

    @Test
    // the manager should return all created tickets
    void returnsAllTickets() {
        Ticket firstTicket = createTicket();
        Ticket secondTicket = ticketManager.createTicket(
            "Printer offline",
            "Printer does not respond on the network.",
            customer,
            Severity.LOW,
            Category.HARDWARE
        );

        List<Ticket> tickets = ticketManager.getAllTickets();

        assertEquals(2, tickets.size());
        assertTrue(tickets.contains(firstTicket));
        assertTrue(tickets.contains(secondTicket));
    }

    @Test
    // a full lifecycle run should keep the ticket data consistent
    void keepsLifecycleDataConsistent() {
        Ticket ticket = createTicket();

        ticketManager.assignTicket(ticket.getId(), supportAgent);
        ticketManager.escalateTicket(ticket.getId());
        ticketManager.resolveTicket(ticket.getId());
        Ticket finalTicket = ticketManager.closeTicket(ticket.getId());
        Ticket storedTicket = ticketManager.getTicketById(ticket.getId());

        assertEquals(TicketStatus.CLOSED, finalTicket.getStatus());
        assertEquals(Severity.HIGH, finalTicket.getSeverity());
        assertEquals(Priority.HIGH, finalTicket.getPriority());
        assertEquals(supportAgent, finalTicket.getAssignedAgent());
        assertEquals(TicketStatus.CLOSED, storedTicket.getStatus());
        assertEquals(Priority.HIGH, storedTicket.getPriority());
        assertEquals(supportAgent, storedTicket.getAssignedAgent());
    }

    @Test
    // recalculating priority should update the saved ticket
    void recalculatesPriority() {
        Ticket ticket = createTicket();

        Priority priority = ticketManager.recalculatePriority(ticket.getId());

        assertEquals(Priority.MEDIUM, priority);
        assertEquals(Priority.MEDIUM, ticketManager.getTicketById(ticket.getId()).getPriority());
    }

    // builds the standard ticket used by most manager tests
    private Ticket createTicket() {
        return ticketManager.createTicket(
            "VPN issue",
            "Customer cannot connect to VPN.",
            customer,
            Severity.MEDIUM,
            Category.NETWORK
        );
    }
}
