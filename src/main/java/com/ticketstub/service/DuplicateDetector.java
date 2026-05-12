package com.ticketstub.service;

import com.ticketstub.model.Ticket;

import java.util.ArrayList;
import java.util.List;

public class DuplicateDetector {
    // checks whether a new ticket matches anything already in the system
    public boolean isDuplicate(Ticket candidateTicket, List<Ticket> existingTickets) {
        for (Ticket existingTicket : existingTickets) {
            if (isDuplicate(candidateTicket, existingTicket)) {
                return true;
            }
        }

        return false;
    }

    // returns the specific tickets that match the candidate
    public List<Ticket> findDuplicates(Ticket candidateTicket, List<Ticket> existingTickets) {
        List<Ticket> duplicates = new ArrayList<>();

        for (Ticket existingTicket : existingTickets) {
            if (isDuplicate(candidateTicket, existingTicket)) {
                duplicates.add(existingTicket);
            }
        }

        return duplicates;
    }

    // compares the fields we treat as the duplicate signature
    private boolean isDuplicate(Ticket firstTicket, Ticket secondTicket) {
        return normalize(firstTicket.getTitle()).equals(normalize(secondTicket.getTitle()))
            && normalize(firstTicket.getDescription()).equals(normalize(secondTicket.getDescription()));
    }

    // normalizes text before comparing it
    private String normalize(String value) {
        // This keeps small casing and spacing differences from sneaking past the duplicate check.
        return value == null ? "" : value.trim().replaceAll("\\s+", " ").toLowerCase();
    }
}
