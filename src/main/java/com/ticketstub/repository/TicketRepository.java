package com.ticketstub.repository;

import com.ticketstub.exception.TicketNotFoundException;
import com.ticketstub.model.Ticket;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TicketRepository {
    private final Map<Integer, Ticket> tickets = new HashMap<>();
    private int nextId = 1;

    // saves a ticket and assigns an id if it does not have one yet
    public Ticket save(Ticket ticket) {
        if (ticket.getId() <= 0) {
            ticket.setId(nextId++);
        }

        tickets.put(ticket.getId(), ticket);
        return ticket;
    }

    // looks up one ticket by id or throws if it is missing
    public Ticket findById(int id) {
        Ticket ticket = tickets.get(id);
        if (ticket == null) {
            throw new TicketNotFoundException("Ticket with id " + id + " was not found.");
        }
        return ticket;
    }

    // returns all tickets currently stored in memory
    public List<Ticket> findAll() {
        return new ArrayList<>(tickets.values());
    }

    // deletes one ticket by id
    public void deleteById(int id) {
        if (!tickets.containsKey(id)) {
            throw new TicketNotFoundException("Ticket with id " + id + " was not found.");
        }
        tickets.remove(id);
    }

    // checks whether a ticket id is already in the repository
    public boolean exists(int id) {
        return tickets.containsKey(id);
    }
}
