package com.ticketstub.model;

import java.time.LocalDateTime;

public class Ticket {
    private int id;
    private final String title;
    private final String description;
    private final Customer customer;
    private Severity severity;
    private final Category category;
    private final LocalDateTime createdAt;
    private TicketStatus status;
    private Priority priority;
    private SupportAgent assignedAgent;

    // builds a new ticket and fills in the current time automatically
    public Ticket(String title, String description, Customer customer, Severity severity, Category category) {
        this(0, title, description, customer, severity, category, LocalDateTime.now());
    }

    // builds a ticket with a specific id but still uses the current time
    public Ticket(int id, String title, String description, Customer customer, Severity severity, Category category) {
        this(id, title, description, customer, severity, category, LocalDateTime.now());
    }

    // builds a ticket with the full set of stored fields
    public Ticket(
        int id,
        String title,
        String description,
        Customer customer,
        Severity severity,
        Category category,
        LocalDateTime createdAt
    ) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.customer = customer;
        this.severity = severity;
        this.category = category;
        this.createdAt = createdAt;
        this.status = TicketStatus.NEW;
        this.priority = Priority.LOW;
    }

    // returns the ticket id
    public int getId() {
        return id;
    }

    // lets the repository assign an id when the ticket is first saved
    public void setId(int id) {
        this.id = id;
    }

    // returns the short summary title for the ticket
    public String getTitle() {
        return title;
    }

    // returns the full problem description
    public String getDescription() {
        return description;
    }

    // returns the customer who opened the ticket
    public Customer getCustomer() {
        return customer;
    }

    // returns the current severity level
    public Severity getSeverity() {
        return severity;
    }

    // updates the severity after an escalation
    public void setSeverity(Severity severity) {
        this.severity = severity;
    }

    // returns the ticket category
    public Category getCategory() {
        return category;
    }

    // returns when the ticket was created
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    // returns the current ticket status
    public TicketStatus getStatus() {
        return status;
    }

    // updates the ticket status during its lifecycle
    public void setStatus(TicketStatus status) {
        this.status = status;
    }

    // returns the calculated priority level
    public Priority getPriority() {
        return priority;
    }

    // stores the latest calculated priority
    public void setPriority(Priority priority) {
        this.priority = priority;
    }

    // returns the assigned support agent, if there is one
    public SupportAgent getAssignedAgent() {
        return assignedAgent;
    }

    // assigns or updates the agent on this ticket
    public void setAssignedAgent(SupportAgent assignedAgent) {
        this.assignedAgent = assignedAgent;
    }

    @Override
    // for logging tickets
    public String toString() {
        return "Ticket{"
            + "id=" + id
            + ", title='" + title + '\''
            + ", customer=" + customer.getName()
            + ", severity=" + severity
            + ", priority=" + priority
            + ", category=" + category
            + ", status=" + status
            + ", assignedAgent=" + (assignedAgent == null ? "unassigned" : assignedAgent.getName())
            + '}';
    }
}
