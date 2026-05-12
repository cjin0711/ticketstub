package com.ticketstub.service;

import java.util.List;

import com.ticketstub.exception.IllegalTicketStateException;
import com.ticketstub.exception.InvalidTicketException;
import com.ticketstub.model.Category;
import com.ticketstub.model.Customer;
import com.ticketstub.model.Priority;
import com.ticketstub.model.Severity;
import com.ticketstub.model.SupportAgent;
import com.ticketstub.model.Ticket;
import com.ticketstub.model.TicketStatus;
import com.ticketstub.repository.TicketRepository;

public class TicketManager {
    private final TicketRepository ticketRepository;
    private final ValidationService validationService;
    private final PriorityCalculator priorityCalculator;
    private final DuplicateDetector duplicateDetector;

    // creates a manager with the default helper services
    public TicketManager(TicketRepository ticketRepository, ValidationService validationService) {
        this(ticketRepository, validationService, new PriorityCalculator(), new DuplicateDetector());
    }

    // lets tests or other callers swap in a custom priority calculator
    public TicketManager(
        TicketRepository ticketRepository,
        ValidationService validationService,
        PriorityCalculator priorityCalculator
    ) {
        this(ticketRepository, validationService, priorityCalculator, new DuplicateDetector());
    }

    // builds the manager with all of its collaborators
    public TicketManager(
        TicketRepository ticketRepository,
        ValidationService validationService,
        PriorityCalculator priorityCalculator,
        DuplicateDetector duplicateDetector
    ) {
        this.ticketRepository = ticketRepository;
        this.validationService = validationService;
        this.priorityCalculator = priorityCalculator;
        this.duplicateDetector = duplicateDetector;
    }

    // validates and saves a new ticket
    public Ticket createTicket(String title, String description, Customer customer, Severity severity, Category category) {
        validationService.validateTicket(title, description, customer, severity, category);

        Ticket ticket = new Ticket(title, description, customer, severity, category);
        List<Ticket> existingTickets = ticketRepository.findAll();

        if (duplicateDetector.isDuplicate(ticket, existingTickets)) {
            throw new InvalidTicketException("Duplicate ticket detected. A matching title and description already exist.");
        }

        ticket.setPriority(priorityCalculator.calculatePriority(ticket));
        return ticketRepository.save(ticket);
    }

    // assigns a support agent and moves the ticket into the assigned state
    public Ticket assignTicket(int ticketId, SupportAgent agent) {
        if (agent == null) {
            throw new InvalidTicketException("Assigned agent cannot be null.");
        }

        Ticket ticket = getActiveTicket(ticketId);
        ticket.setAssignedAgent(agent);
        ticket.setStatus(TicketStatus.ASSIGNED);
        return ticketRepository.save(ticket);
    }

    // raises the severity and refreshes the priority
    public Ticket escalateTicket(int ticketId) {
        Ticket ticket = getActiveTicket(ticketId);
        ticket.setSeverity(ticket.getSeverity().escalate());
        ticket.setPriority(priorityCalculator.calculatePriority(ticket));
        ticket.setStatus(TicketStatus.ESCALATED);
        return ticketRepository.save(ticket);
    }

    // marks a ticket as resolved
    public Ticket resolveTicket(int ticketId) {
        Ticket ticket = getActiveTicket(ticketId);
        ticket.setStatus(TicketStatus.RESOLVED);
        return ticketRepository.save(ticket);
    }

    // marks a ticket as closed
    public Ticket closeTicket(int ticketId) {
        Ticket ticket = getActiveTicket(ticketId);
        ticket.setStatus(TicketStatus.CLOSED);
        return ticketRepository.save(ticket);
    }

    // removes a ticket from the repository
    public void deleteTicket(int ticketId) {
        ticketRepository.deleteById(ticketId);
    }

    // returns one ticket by id
    public Ticket getTicketById(int ticketId) {
        return ticketRepository.findById(ticketId);
    }

    // returns every stored ticket
    public List<Ticket> getAllTickets() {
        return ticketRepository.findAll();
    }

    // re-runs the priority calculation for one ticket
    public Priority recalculatePriority(int ticketId) {
        Ticket ticket = ticketRepository.findById(ticketId);
        Priority updatedPriority = priorityCalculator.calculatePriority(ticket);
        ticket.setPriority(updatedPriority);
        ticketRepository.save(ticket);  
        return updatedPriority;
    }

    // loads a ticket and blocks actions on already closed tickets
    private Ticket getActiveTicket(int ticketId) {
        Ticket ticket = ticketRepository.findById(ticketId);
        if (ticket.getStatus() == TicketStatus.CLOSED) {
            throw new IllegalTicketStateException("Ticket " + ticketId + " is already closed.");
        }
        return ticket;
    }
}
